package com.example.notemark.auth.presentation.registration

data class RegisterState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val repeatPassword: String = "",
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val repeatPasswordError: String? = null,
    val isRegistering: Boolean = false,
    val canCreateAccount: Boolean = false
)
