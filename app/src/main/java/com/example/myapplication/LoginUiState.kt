package com.example.myapplication

sealed interface LoginUiState {
    data object Idle : LoginUiState
    data object Loading : LoginUiState
    data object Success : LoginUiState
    data class Locked(val secondsRemaining: Int) : LoginUiState
    data object Offline : LoginUiState
    data class Error(val errorType: ErrorType, val message: String) : LoginUiState
    data class CredentialsLoaded(val username: String, val password: SecureString) : LoginUiState
}
