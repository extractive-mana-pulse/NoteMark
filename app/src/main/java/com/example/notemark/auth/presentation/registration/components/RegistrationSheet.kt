package com.example.notemark.auth.presentation.registration.components

import androidx.compose.foundation.layout.Arrangement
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
import com.example.notemark.auth.presentation.registration.RegisterAction
import com.example.notemark.auth.presentation.registration.RegisterState
import com.example.notemark.core.components.NoteMarkButton
import com.example.notemark.core.components.NoteMarkLink
import com.example.notemark.core.components.NoteMarkTextField

@Composable
internal fun RegistrationSheet(
    state: RegisterState,
    onAction: (RegisterAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        NoteMarkTextField(
            text = state.username,
            onValueChange = { onAction(RegisterAction.OnUsernameChange(it)) },
            label = stringResource(R.string.username),
            hint = stringResource(R.string.username),
            isInputSecret = false,
            modifier = Modifier.fillMaxWidth(),
            focusManager = focusManager,
            focusDirection = FocusDirection.Down,
            imeAction = ImeAction.Next,
            showFocusText = stringResource(R.string.username_template),
            errorText = state.usernameError,
            isError = state.usernameError != null
        )

        NoteMarkTextField(
            text = state.email,
            onValueChange = { onAction(RegisterAction.OnEmailChange(it)) },
            label = stringResource(R.string.email),
            hint = stringResource(R.string.email_sample),
            isInputSecret = false,
            modifier = Modifier.fillMaxWidth(),
            focusManager = focusManager,
            focusDirection = FocusDirection.Down,
            imeAction = ImeAction.Next,
            errorText = state.emailError,
            isError = state.emailError != null
        )

        NoteMarkTextField(
            text = state.password,
            onValueChange = { onAction(RegisterAction.OnPasswordChange(it)) },
            label = stringResource(R.string.password),
            hint = stringResource(R.string.password),
            isInputSecret = true,
            modifier = Modifier.fillMaxWidth(),
            focusManager = focusManager,
            focusDirection = FocusDirection.Down,
            imeAction = ImeAction.Next,
            showFocusText = stringResource(R.string.pswd_template),
            errorText = state.passwordError,
            isError = state.passwordError != null
        )

        NoteMarkTextField(
            text = state.repeatPassword,
            onValueChange = { onAction(RegisterAction.OnRepeatPasswordChange(it)) },
            label = stringResource(R.string.repeat_password),
            hint = stringResource(R.string.repeat_password),
            isInputSecret = true,
            modifier = Modifier.fillMaxWidth(),
            focusManager = focusManager,
            focusDirection = FocusDirection.Down,
            imeAction = ImeAction.Done,
            errorText = state.repeatPasswordError,
            isError = state.repeatPasswordError != null
        )

        Spacer(modifier = Modifier.height(16.dp))

        NoteMarkButton(
            text = if (state.isRegistering) "" else stringResource(R.string.create_account),
            onClick = { onAction(RegisterAction.OnCreateClick) },
            modifier = Modifier.fillMaxWidth(),
            enabled = state.canCreateAccount && !state.isRegistering,
            isLoading = state.isRegistering
        )

        Spacer(modifier = Modifier.height(8.dp))

        NoteMarkLink(
            text = stringResource(R.string.already_have_an_account),
            onClick = { onAction(RegisterAction.OnLoginClick) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}