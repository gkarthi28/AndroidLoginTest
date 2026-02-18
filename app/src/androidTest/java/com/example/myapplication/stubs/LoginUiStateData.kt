package com.example.myapplication.stubs

data class LoginUiStateData(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccessful: Boolean = false,
    val isRememberMeChecked: Boolean = false,
    val isButtonEnabled: Boolean = true)