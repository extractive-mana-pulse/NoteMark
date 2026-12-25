package com.example.notemark.auth.presentation.login

import com.example.notemark.auth.presentation.UiText

sealed interface LoginEvent {
    data object LoginSuccess : LoginEvent
    data class Error(val message: UiText) : LoginEvent
}