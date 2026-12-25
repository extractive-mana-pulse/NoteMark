package com.example.notemark.auth.presentation.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notemark.R
import com.example.notemark.auth.data.remote.api.RegistrationService
import com.example.notemark.auth.domain.model.RegistrationModel
import com.example.notemark.auth.presentation.UiText
import com.example.notemark.auth.presentation.util.FormValidation
import com.example.notemark.auth.presentation.util.ValidationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val registrationService: RegistrationService
): ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state = _state.asStateFlow()

    private val _events = Channel<RegisterEvent>()
    val events = _events.receiveAsFlow()

    fun onAction(action: RegisterAction) {
        when(action) {
            RegisterAction.OnCreateClick -> createAccount()
            is RegisterAction.OnUsernameChange -> { updateForm { it.copy(username = action.username) } }
            is RegisterAction.OnEmailChange -> { updateForm { it.copy(email = action.email) } }
            is RegisterAction.OnPasswordChange -> { updateForm { it.copy(password = action.password) } }
            is RegisterAction.OnRepeatPasswordChange -> { updateForm { it.copy(repeatPassword = action.repeatPassword) } }
            RegisterAction.OnLoginClick -> Unit
        }
    }

    private fun updateForm(transform: (RegisterState) -> RegisterState) {
        _state.update { old ->
            val new = transform(old)
            new.copy(
                usernameError = FormValidation.validateUsername(new.username).errorMessage(),
                emailError = FormValidation.validateEmail(new.email).errorMessage(),
                passwordError = FormValidation.validatePassword(new.password).errorMessage(),
                repeatPasswordError = FormValidation
                    .validateRepeatPassword(new.password, new.repeatPassword)
                    .errorMessage(),
                canCreateAccount = FormValidation.isFormValid(
                    username = new.username,
                    email = new.email,
                    password = new.password,
                    repeatPassword = new.repeatPassword
                )
            )
        }
    }

    private fun ValidationResult.errorMessage(): String? =
        (this as? ValidationResult.Error)?.message

    private fun createAccount() {
        val current = _state.value
        if (!current.canCreateAccount || current.isRegistering) return
        viewModelScope.launch {
            _state.update { it.copy(isRegistering = true) }
            try {
                val result = registrationService.register(RegistrationModel(
                    current.username,
                    current.email,
                    current.password
                ))
                if (result != null) {
                    _events.send(RegisterEvent.CreateSuccess)
                } else {
                    _events.send(RegisterEvent.Error(UiText.StringResource(R.string.create_account_error)))
                }
            } catch (e: Exception) {
                _events.send(RegisterEvent.Error(UiText.DynamicString(e.message ?: "Unknown error")))
            } finally {
                _state.update { it.copy(isRegistering = false) }
            }
        }
    }
}