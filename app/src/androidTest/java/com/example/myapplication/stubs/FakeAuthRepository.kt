package com.example.myapplication.stubs

import com.example.myapplication.AuthRepository
import com.example.myapplication.SecureString

class FakeAuthRepository : AuthRepository {
    private var savedUsername: String? = null
    private var savedPassword: SecureString? = null

    override suspend fun login(username: String, password: SecureString): Result<Boolean> {
        // Using a hardcoded comparison for the stub. 
        // In a real app, you'd avoid String literals if possible or use contentEquals
        return if (username == "karthik" && password.contentEquals("1234")) {
            Result.success(true)
        } else {
            Result.failure(Exception("Invalid credentials"))
        }
    }

    override suspend fun saveRememberMe(username: String, password: SecureString) {
        savedUsername = username
        // We need to copy the SecureString because the original will be cleared
        savedPassword = SecureString.fromString(password.use { String(it) }) 
    }

    override suspend fun getRememberedCredentials(): Pair<String, SecureString>? {
        return if (savedUsername != null && savedPassword != null) {
            // Return a copy or the same one? If we return the same one, 
            // the VM will clear it. So we should return a copy for the next call if it's a "saved" state.
            // But usually getRememberedCredentials is called once.
            val passwordCopy = SecureString.fromString(savedPassword!!.use { String(it) })
            savedUsername!! to passwordCopy
        } else {
            null
        }
    }

    override suspend fun logout() {
        savedUsername = null
        savedPassword?.clear()
        savedPassword = null
    }
}
