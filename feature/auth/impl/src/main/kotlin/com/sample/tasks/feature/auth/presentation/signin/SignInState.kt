package com.sample.tasks.feature.auth.presentation.signin

import androidx.compose.foundation.text.input.TextFieldState
import com.sample.tasks.core.presentation.text.UiText

data class SignInState(
    val emailField: TextFieldState = TextFieldState(),
    val passwordField: TextFieldState = TextFieldState(),
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val showFieldErrors: Boolean = false,
    val error: UiText? = null,
    val isSigningIn: Boolean = false,
    val isSessionExpired: Boolean = false,
)
