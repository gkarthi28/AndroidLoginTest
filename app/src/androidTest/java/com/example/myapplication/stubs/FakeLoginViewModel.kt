package com.example.myapplication.stubs

import androidx.lifecycle.SavedStateHandle
import com.example.myapplication.ErrorType
import com.example.myapplication.LoginUiState
import com.example.myapplication.LoginViewModel
import com.example.myapplication.SecureString

class FakeLoginViewModel(
    savedStateHandle: SavedStateHandle = SavedStateHandle()
) : LoginViewModel(
    authRepository = FakeAuthRepository(),
    networkMonitor = FakeNetworkMonitor(),
    savedStateHandle = savedStateHandle
) {

    fun setLoading() {
        _uiState.value = LoginUiState.Loading
    }

    fun setError(message: String) {
        _uiState.value = LoginUiState.Error(ErrorType.INVALID_CREDENTIALS, message)
    }

    fun setLocked(seconds: Int = 30) {
        _uiState.value = LoginUiState.Locked(seconds)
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
        _uiState.value = LoginUiState.CredentialsLoaded(username, SecureString.fromString(password))
    }

    override fun login(username: String, password: SecureString, rememberMe: Boolean) {
        super.login(username, password, rememberMe)
    }
}
