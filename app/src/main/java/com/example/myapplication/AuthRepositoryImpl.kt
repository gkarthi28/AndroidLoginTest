package com.example.myapplication

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import java.io.IOException

class AuthRepositoryImpl(
    private val context: Context
) : AuthRepository {

    private val cryptoManager = CryptoManager()

    override suspend fun login(
        username: String,
        password: SecureString
    ): Result<Boolean> {
        return try {
            withTimeout(10000L) {
                delay(1000)

                // Comparing with BuildConfig.DUMMY_PASSWORD (which is a String)
                if (
                    username == BuildConfig.DUMMY_USERNAME &&
                    password.contentEquals(BuildConfig.DUMMY_PASSWORD)
                ) {
                    Result.success(true)
                } else {
                    Result.failure(Exception("Invalid credentials"))
                }
            }
        } catch (_: TimeoutCancellationException) {
            Result.failure(
                Exception("Request timed out. Please try again.")
            )
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            // Ideally we don't clear it here if it's passed from outside, 
            // but for security it's better to ensure it's cleared eventually.
            // However, the caller might still need it (though they shouldn't).
            // Usually, the one who creates it should clear it.
        }
    }

    override suspend fun saveRememberMe(
        username: String,
        password: SecureString
    ) {
        val encryptedPassword =
            cryptoManager.encrypt(password)

        context.dataStore.edit { prefs ->
            prefs[AuthKeys.USERNAME] = username
            prefs[AuthKeys.PASSWORD] = encryptedPassword
        }
    }

    override suspend fun getRememberedCredentials():
            Pair<String, SecureString>? {

        val prefs = try {
            context.dataStore.data.first()
        } catch (_: IOException) {
            emptyPreferences()
        }

        val username = prefs[AuthKeys.USERNAME]
        val encryptedPassword = prefs[AuthKeys.PASSWORD]

        if (
            username.isNullOrEmpty() ||
            encryptedPassword.isNullOrEmpty()
        ) {
            return null
        }

        val decryptedPassword =
            cryptoManager.decryptToSecureString(encryptedPassword)

        return username to decryptedPassword
    }

    override suspend fun logout() {
        context.dataStore.edit {
            it.clear()
        }
    }
}
