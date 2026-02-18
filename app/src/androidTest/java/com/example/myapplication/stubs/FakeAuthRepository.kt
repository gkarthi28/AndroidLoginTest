package com.example.myapplication.stubs

import android.content.SharedPreferences
import com.example.myapplication.AuthRepository

class FakeAuthRepository : AuthRepository {
    private var username: String? = null

    override suspend fun login(username: String, password: String): Result<Boolean> {
        return if (username == "karthik" && password == "1234") {
            Result.success(true)
        } else {
            Result.failure(Exception("Invalid credentials"))
        }
    }

    override suspend fun saveRememberMe(username: String, password: String) {


    }

    override suspend fun getRememberedCredentials(): Pair<String, String>? {
          return null;
    }


}
