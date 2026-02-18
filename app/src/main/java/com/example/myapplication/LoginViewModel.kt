package com.example.myapplication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

open class LoginViewModel(
    private val authRepository: AuthRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    protected val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private var failedAttempts = 0
    private val maxAttempts = 3

    init {
        viewModelScope.launch {
            authRepository.getRememberedCredentials()?.let {
                _uiState.value = LoginUiState.CredentialsLoaded(it.first, it.second)
            }
        }
    }

    open fun login(username: String, password: String, rememberMe: Boolean) {
        viewModelScope.launch {
            networkMonitor.isConnected.first().let { isOnline ->
                if (!isOnline) {
                    _uiState.value = LoginUiState.Offline
                    return@launch
                }
            }

            if (failedAttempts >= maxAttempts) {
                _uiState.value = LoginUiState.Locked
                return@launch
            }

            _uiState.value = LoginUiState.Loading

            try {
                val result = authRepository.login(username, password)
                if (result.isSuccess) {
                    if (rememberMe) authRepository.saveRememberMe(username, password)
                    _uiState.value = LoginUiState.Success
                    failedAttempts = 0
                } else {
                    failedAttempts++
                    _uiState.value = if (failedAttempts >= maxAttempts)
                        LoginUiState.Locked
                    else
                        LoginUiState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
                }
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }

    fun resetLockout() {
        failedAttempts = 0
        _uiState.value = LoginUiState.Idle
    }

    fun resetState() {
        _uiState.value = LoginUiState.Idle
    }
}
