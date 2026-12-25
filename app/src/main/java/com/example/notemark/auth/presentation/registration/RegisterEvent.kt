package com.example.notemark.auth.presentation.registration

import com.example.notemark.auth.presentation.UiText

sealed interface RegisterEvent {
    data object CreateSuccess : RegisterEvent
    data class Error(val message: UiText) : RegisterEvent
}