package com.example.notemark.auth.presentation.registration

sealed interface RegisterAction {
    data class OnUsernameChange(val username: String) : RegisterAction
    data class OnEmailChange(val email: String) : RegisterAction
    data class OnPasswordChange(val password: String) : RegisterAction
    data class OnRepeatPasswordChange(val repeatPassword: String) : RegisterAction
    data object OnCreateClick : RegisterAction
    data object OnLoginClick : RegisterAction
}