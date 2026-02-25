package com.example.myapplication

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

internal val Context.dataStore by preferencesDataStore("user_prefs")

class AuthRepositoryImpl(private val context: Context) : AuthRepository {

    private object PreferencesKeys {
        val USERNAME = stringPreferencesKey("username")
        val PASSWORD = stringPreferencesKey("password")
    }

    private val dummyUser = "user"
    private val dummyPassword = "pass"

    override suspend fun login(username: String, password: String): Result<Boolean> {
        delay(1000) // Simulate network
        return if (username == dummyUser && password == dummyPassword) {
            Result.success(true)
        } else {
            Result.failure(Exception("Invalid credentials"))
        }
    }

    override suspend fun saveRememberMe(username: String, password: String) {
        context.dataStore.edit {
            it[PreferencesKeys.USERNAME] = username
            it[PreferencesKeys.PASSWORD] = password
        }
    }

    override suspend fun getRememberedCredentials(): Pair<String, String>? {
        val preferences = context.dataStore.data.first()
        val username = preferences[PreferencesKeys.USERNAME]
        val password = preferences[PreferencesKeys.PASSWORD]

        return if (username != null && password != null) {
            username to password
        } else {
            null
        }
    }
}