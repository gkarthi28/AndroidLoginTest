package com.example.myapplication

import android.util.Patterns
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.cancel
import kotlin.coroutines.cancellation.CancellationException

open class LoginViewModel(
    private val authRepository: AuthRepository,
    private val networkMonitor: NetworkMonitor,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    protected val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private companion object {
        const val KEY_FAILED_ATTEMPTS = "failed_attempts"
        const val KEY_LOCKOUT_END_TIME = "lockout_end_time"
        const val LOCKOUT_DURATION_MS = 30_000L // 30 seconds lockout
        const val MIN_PASSWORD_LENGTH = 6
    }

    protected var failedAttempts: Int
        get() = savedStateHandle[KEY_FAILED_ATTEMPTS] ?: 0
        set(value) {
            savedStateHandle[KEY_FAILED_ATTEMPTS] = value
        }

    private var lockoutEndTime: Long
        get() = savedStateHandle[KEY_LOCKOUT_END_TIME] ?: 0L
        set(value) {
            savedStateHandle[KEY_LOCKOUT_END_TIME] = value
        }

    private val maxAttempts = 3
    private var lockoutJob: Job? = null

    init {
        checkLockoutOnStart()
        viewModelScope.launch {
            authRepository.getRememberedCredentials()?.let { (username, password) ->
                if (_uiState.value !is LoginUiState.Locked) {
                    _uiState.value = LoginUiState.CredentialsLoaded(username, password)
                }
            }
        }
    }

    private fun checkLockoutOnStart() {
        val now = System.currentTimeMillis()
        if (lockoutEndTime > now) {
            startLockoutTimer(lockoutEndTime)
        } else if (failedAttempts >= maxAttempts) {
            // Lockout expired while app was away
            resetLockoutInternal()
        }
    }

    private fun startLockoutTimer(endTime: Long) {
        lockoutJob?.cancel()
        lockoutJob = viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                val remainingMs = endTime - now
                if (remainingMs <= 0) break

                val secondsRemaining = (remainingMs / 1000).toInt() + 1
                _uiState.value = LoginUiState.Locked(secondsRemaining)
                delay(1000)
            }
            resetLockoutInternal()
        }
    }

    private fun resetLockoutInternal() {
        failedAttempts = 0
        lockoutEndTime = 0
        _uiState.value = LoginUiState.Idle
    }

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    open fun login(username: String, password: SecureString, rememberMe: Boolean) {
        // Client-side Validation
        if (username.isBlank()) {
            _uiState.value = LoginUiState.Error(ErrorType.VALIDATION_ERROR, "Username cannot be empty")
            password.clear()
            return
        }
        if (!isValidEmail(username)) {
            _uiState.value = LoginUiState.Error(ErrorType.VALIDATION_ERROR, "Invalid email format")
            password.clear()
            return
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            _uiState.value = LoginUiState.Error(ErrorType.VALIDATION_ERROR, "Password must be at least $MIN_PASSWORD_LENGTH characters")
            password.clear()
            return
        }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            if (lockoutEndTime > now) {
                password.clear()
                return@launch
            }

            _uiState.value = LoginUiState.Loading

            try {
                // Using coroutineScope to coordinate network monitoring with the login request
                coroutineScope {
                    val networkWatcher = launch {
                        networkMonitor.isConnected.collect { isOnline ->
                            if (!isOnline) {
                                _uiState.value = LoginUiState.Offline
                                this@coroutineScope.cancel("Network connection lost")
                            }
                        }
                    }

                    val result = authRepository.login(username, password)
                    networkWatcher.cancel() // Stop watching if login completes

                    if (result.isSuccess) {
                        if (rememberMe) authRepository.saveRememberMe(username, password)
                        _uiState.value = LoginUiState.Success
                        failedAttempts = 0
                        lockoutEndTime = 0
                    } else {
                        failedAttempts++
                        if (failedAttempts >= maxAttempts) {
                            lockoutEndTime = System.currentTimeMillis() + LOCKOUT_DURATION_MS
                            startLockoutTimer(lockoutEndTime)
                        } else {
                            val message = result.exceptionOrNull()?.message ?: "Invalid credentials"
                            _uiState.value = LoginUiState.Error(ErrorType.INVALID_CREDENTIALS, message)
                        }
                    }
                }
            } catch (e: CancellationException) {
                // If cancelled by network watcher, state is already set to Offline
                if (_uiState.value != LoginUiState.Offline) {
                    _uiState.value = LoginUiState.Idle
                }
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(ErrorType.UNKNOWN, e.localizedMessage ?: "Unknown error")
            } finally {
                password.clear()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            lockoutJob?.cancel()
            resetLockoutInternal()
        }
    }

    fun resetLockout() {
        lockoutJob?.cancel()
        resetLockoutInternal()
    }

    open fun resetState() {
        if (_uiState.value !is LoginUiState.Locked) {
            _uiState.value = LoginUiState.Idle
        }
    }
}
