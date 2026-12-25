package com.example.notemark.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notemark.R
import com.example.notemark.auth.data.remote.api.LoginService
import com.example.notemark.auth.domain.Result
import com.example.notemark.auth.domain.UserDataValidator
import com.example.notemark.auth.domain.model.LoginModel
import com.example.notemark.auth.presentation.UiText
import com.example.notemark.core.manager.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginService: LoginService,
    private val sessionManager: SessionManager
): ViewModel() {

    private val validator = UserDataValidator()

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    private val _events = Channel<LoginEvent>()
    val events = _events.receiveAsFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.OnEmailChange -> updateForm { it.copy(email = action.email) }
            LoginAction.OnLoginClick -> login()
            is LoginAction.OnPasswordChange -> updateForm { it.copy(password = action.password) }
            LoginAction.OnRegisterClick -> Unit
        }
    }

    private fun updateForm(transform: (LoginState) -> LoginState) {
        _state.update { old ->
            val new = transform(old)
            new.copy(
                canLogin = new.password.isNotBlank() &&
                        validator.validateEmail(new.email) is Result.Success
            )
        }
    }

    private fun login() {
        val current = _state.value
        if (!current.canLogin || current.isLoggingIn) return
        viewModelScope.launch {
            _state.update { it.copy(isLoggingIn = true) }
            try {
                val result = loginService.login(LoginModel(current.email, current.password))
                if (result != null) {
                    sessionManager.saveTokens(
                        accessToken = result.accessToken,
                        refreshToken = result.refreshToken
                    )
                    sessionManager.saveUserName(result.username)
                    _events.send(LoginEvent.LoginSuccess)
                } else {
                    _events.send(LoginEvent.Error(UiText.StringResource(R.string.invalid_login_credentials)))
                }
            } catch (e: Exception) {
                _events.send(LoginEvent.Error(UiText.DynamicString(e.message ?: "Unknown error")))
            } finally {
                _state.update { it.copy(isLoggingIn = false) }
            }
        }
    }
}