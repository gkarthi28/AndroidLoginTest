package com.example.myapplication


interface AuthRepository {
    suspend fun login(username: String, password: SecureString): Result<Boolean>
    suspend fun saveRememberMe(username: String, password: SecureString)
    suspend fun getRememberedCredentials(): Pair<String, SecureString>?
    suspend fun logout()
}
