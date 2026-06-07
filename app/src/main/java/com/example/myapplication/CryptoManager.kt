package com.example.myapplication

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.Charset
import java.security.KeyStore
import java.util.Arrays
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class CryptoManager {

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "auth_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply {
            load(null)
        }

        keyStore.getKey(KEY_ALIAS, null)?.let {
            return it as SecretKey
        }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )

        keyGenerator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        )

        return keyGenerator.generateKey()
    }

    fun encrypt(secureString: SecureString): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())

        val iv = cipher.iv
        val encryptedBytes = secureString.use { chars ->
            val charBuffer = CharBuffer.wrap(chars)
            val byteBuffer = Charset.forName("UTF-8").encode(charBuffer)
            val bytes = ByteArray(byteBuffer.remaining())
            byteBuffer.get(bytes)
            
            val result = cipher.doFinal(bytes)
            
            // Clear temporary byte array
            Arrays.fill(bytes, 0.toByte())
            // Clear byteBuffer
            byteBuffer.clear()
            Arrays.fill(byteBuffer.array(), 0.toByte())
            
            result
        }

        val combinedBuffer = ByteBuffer.allocate(iv.size + encryptedBytes.size)
        combinedBuffer.put(iv)
        combinedBuffer.put(encryptedBytes)

        return Base64.encodeToString(
            combinedBuffer.array(),
            Base64.DEFAULT
        )
    }

    fun decryptToSecureString(encryptedText: String): SecureString {
        val combined = Base64.decode(encryptedText, Base64.DEFAULT)

        val byteBuffer = ByteBuffer.wrap(combined)

        val iv = ByteArray(12)
        byteBuffer.get(iv)

        val encryptedBytes = ByteArray(byteBuffer.remaining())
        byteBuffer.get(encryptedBytes)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getOrCreateSecretKey(),
            GCMParameterSpec(128, iv)
        )

        val decryptedBytes = cipher.doFinal(encryptedBytes)
        
        val charBuffer = Charset.forName("UTF-8").decode(ByteBuffer.wrap(decryptedBytes))
        val chars = CharArray(charBuffer.remaining())
        charBuffer.get(chars)

        // Clear sensitive data
        Arrays.fill(decryptedBytes, 0.toByte())
        
        return SecureString(chars)
    }
}
