package com.example.myapplication.stubs

import com.example.myapplication.LoginUiState
import com.example.myapplication.LoginViewModel

class FakeLoginViewModel :
    LoginViewModel(
        authRepository = FakeAuthRepository(),
        networkMonitor = FakeNetworkMonitor()
    ) {

    fun setLoading() {
        _uiState.value = LoginUiState.Loading
    }

    fun setError(message: String) {
        _uiState.value = LoginUiState.Error(message)
    }

    fun setLocked() {

        _uiState.value = LoginUiState.Locked
    }

    fun setOffline() {
        _uiState.value = LoginUiState.Offline
    }

    fun setUnlocked() {
        failedAttempts = 0
        _uiState.value = LoginUiState.Idle
    }

    override fun resetState() {
        _uiState.value = LoginUiState.Idle
    }

    fun setCredentialsLoaded(username: String, password: String) {
        _uiState.value = LoginUiState.CredentialsLoaded(username, password)
    }

    override fun login(username: String, password: String, rememberMe: Boolean) {
        super.login(username, password, rememberMe)
    }
}
