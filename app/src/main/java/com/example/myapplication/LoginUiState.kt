package com.example.myapplication

sealed interface LoginUiState {
    object Idle : LoginUiState
    object Loading : LoginUiState
    object Success : LoginUiState
    object Locked : LoginUiState
    object Offline : LoginUiState
    data class Error(val message: String) : LoginUiState
    data class CredentialsLoaded(val username: String, val password: String) : LoginUiState
}
