package com.sample.tasks.feature.auth.presentation.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.component.AppButton
import com.sample.tasks.core.presentation.component.AppTextField
import com.sample.tasks.core.presentation.text.UiText
import com.sample.tasks.core.presentation.text.asString
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.ContentWidth
import com.sample.tasks.core.presentation.theme.Spacing
import com.sample.tasks.feature.auth.R
import com.sample.tasks.core.presentation.R as CoreR

@Composable
fun SignInScreen(state: SignInState, onIntent: (SignInIntent) -> Unit) {
    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = ContentWidth.max)
                    .fillMaxWidth()
                    .padding(Spacing.large),
                verticalArrangement = Arrangement.spacedBy(Spacing.medium),
            ) {
                Text(
                    text = stringResource(R.string.auth_title_sign_in),
                    style = MaterialTheme.typography.headlineMedium,
                )
                if (state.isSessionExpired) {
                    Text(
                        text = stringResource(CoreR.string.common_error_session_expired),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                AppTextField(
                    state = state.emailField,
                    label = stringResource(R.string.auth_label_email),
                    modifier = Modifier.fillMaxWidth(),
                    isEnabled = !state.isSigningIn,
                    error = state.emailError?.asString(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                )
                OutlinedSecureTextField(
                    state = state.passwordField,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSigningIn,
                    label = { Text(text = stringResource(R.string.auth_label_password)) },
                    isError = state.passwordError != null,
                    supportingText = state.passwordError?.let { error -> { Text(text = error.asString()) } },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    onKeyboardAction = { onIntent(SignInIntent.SignInClicked) },
                )
                state.error?.let { error ->
                    Text(
                        text = error.asString(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                AppButton(
                    text = stringResource(R.string.auth_button_sign_in),
                    onClick = { onIntent(SignInIntent.SignInClicked) },
                    modifier = Modifier.fillMaxWidth(),
                    isLoading = state.isSigningIn,
                )
                DemoAccountHint()
            }
        }
    }
}

@Composable
private fun DemoAccountHint() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Text(
            text = stringResource(R.string.auth_text_demo_account),
            modifier = Modifier.padding(Spacing.medium),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@PreviewLightDark
@Composable
private fun SignInScreenPreview() {
    AppTheme {
        SignInScreen(state = SignInState(), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun SignInScreenErrorPreview() {
    AppTheme {
        SignInScreen(
            state = SignInState(
                emailField = TextFieldState("demo"),
                isSessionExpired = true,
                emailError = UiText.Resource(R.string.auth_error_invalid_email),
                error = UiText.Resource(R.string.auth_error_wrong_credentials),
            ),
            onIntent = {},
        )
    }
}
