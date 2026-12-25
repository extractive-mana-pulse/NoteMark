package com.example.notemark.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notemark.auth.data.remote.api.LogoutService
import com.example.notemark.core.manager.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val logoutService: LogoutService,
    private val sessionManager: SessionManager
): ViewModel() {

    private val _logoutState = MutableStateFlow<LogoutState>(LogoutState.Idle)
    val logoutState: StateFlow<LogoutState> = _logoutState.asStateFlow()

    fun logoutUser(refreshToken: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _logoutState.value = LogoutState.Loading

                // Log out locally even if the server call fails (e.g. the token already expired).
                logoutService.logout(refreshToken = refreshToken)

                sessionManager.clearTokens()

                _logoutState.value = LogoutState.Success("Logged out successfully")
            } catch (e: Exception) {
                sessionManager.clearTokens()
                _logoutState.value = LogoutState.Success("Logged out successfully")
            }
        }
    }

    fun clearState() {
        _logoutState.value = LogoutState.Idle
    }
}

sealed class LogoutState {
    object Idle : LogoutState()
    object Loading : LogoutState()
    data class Success(val message: String) : LogoutState()
    data class Error(val message: String) : LogoutState()
}