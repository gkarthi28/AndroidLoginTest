package com.example.myapplication

interface AuthRepository {
    suspend abstract fun  login(username: String, password: String): Result<Boolean>
    suspend abstract fun saveRememberMe(username: String, password: String)
    suspend abstract fun getRememberedCredentials(): Pair<String, String>?
}
