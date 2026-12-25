package com.example.notemark.auth.presentation.login

data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoggingIn: Boolean = false,
    val canLogin: Boolean = false
)