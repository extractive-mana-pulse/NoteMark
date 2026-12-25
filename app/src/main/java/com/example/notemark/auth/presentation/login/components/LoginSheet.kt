package com.example.notemark.auth.presentation.login.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.notemark.R
import com.example.notemark.auth.presentation.login.LoginAction
import com.example.notemark.auth.presentation.login.LoginState
import com.example.notemark.core.components.NoteMarkButton
import com.example.notemark.core.components.NoteMarkLink
import com.example.notemark.core.components.NoteMarkTextField

@Composable
internal fun LoginSheet(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    Column(
        modifier = modifier
    ) {
        NoteMarkTextField(
            text = state.email,
            onValueChange = { onAction(LoginAction.OnEmailChange(it)) },
            label = stringResource(R.string.email),
            hint = stringResource(R.string.email_sample),
            isInputSecret = false,
            modifier = Modifier.fillMaxWidth(),
            focusManager = focusManager,
            focusDirection = FocusDirection.Down,
            imeAction = ImeAction.Next,
        )

        Spacer(modifier = Modifier.height(16.dp))

        NoteMarkTextField(
            text = state.password,
            onValueChange = { onAction(LoginAction.OnPasswordChange(it)) },
            label = stringResource(R.string.password),
            hint = stringResource(R.string.password),
            isInputSecret = true,
            modifier = Modifier.fillMaxWidth(),
            focusManager = focusManager,
            focusDirection = FocusDirection.Down,
            imeAction = ImeAction.Done,
        )

        Spacer(modifier = Modifier.height(24.dp))

        NoteMarkButton(
            text = if (state.isLoggingIn) "" else stringResource(R.string.login),
            onClick = {
                onAction(LoginAction.OnLoginClick)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = state.canLogin,
            isLoading = state.isLoggingIn
        )

        Spacer(modifier = Modifier.height(24.dp))

        NoteMarkLink(
            text = stringResource(R.string.dont_have_an_account),
            onClick = { onAction(LoginAction.OnRegisterClick) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}