package com.sample.tasks.feature.auth.presentation.signin

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.sample.tasks.core.domain.error.BadRequestException
import com.sample.tasks.core.domain.error.ConflictException
import com.sample.tasks.core.domain.error.DomainException
import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.core.domain.error.NoConnectionException
import com.sample.tasks.core.domain.error.NotFoundException
import com.sample.tasks.core.domain.error.ServerErrorException
import com.sample.tasks.core.domain.error.UnauthorizedException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.presentation.error.toUiText
import com.sample.tasks.core.presentation.mvi.MviViewModel
import com.sample.tasks.core.presentation.text.UiText
import com.sample.tasks.feature.auth.R
import com.sample.tasks.feature.auth.domain.AuthRepository
import com.sample.tasks.feature.auth.domain.model.SignInValidation
import com.sample.tasks.feature.auth.domain.usecase.SignInUseCase
import com.sample.tasks.feature.auth.domain.usecase.ValidateSignInUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(SavedStateHandleSaveableApi::class)
class SignInViewModel(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    private val validateSignInUseCase: ValidateSignInUseCase,
    private val signInUseCase: SignInUseCase,
) : MviViewModel<SignInState, SignInIntent, Nothing>(
    // The e-mail survives process death. The password is deliberately not saved.
    SignInState(emailField = savedStateHandle.saveable(KEY_EMAIL, saver = TextFieldState.Saver) { TextFieldState() }),
) {

    private val emailField = localState.value.emailField
    private val passwordField = localState.value.passwordField

    init {
        viewModelScope.launch { prefillEmail() }
    }

    override val state: StateFlow<SignInState> = combine(
        localState,
        authRepository.observeExpiredSessionEmail(),
        snapshotFlow { validateFields() },
    ) { local, expiredSessionEmail, validation ->
        local.copy(
            isSessionExpired = expiredSessionEmail != null,
            // Field errors appear after the first attempt and then follow the text, so they go away once it is fixed.
            emailError = if (local.showFieldErrors && !validation.isEmailValid) {
                UiText.Resource(R.string.auth_error_invalid_email)
            } else {
                null
            },
            passwordError = if (local.showFieldErrors && !validation.isPasswordValid) {
                UiText.Plural(R.plurals.auth_error_short_password, ValidateSignInUseCase.MIN_PASSWORD_LENGTH)
            } else {
                null
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localState.value)

    override fun onIntent(intent: SignInIntent) {
        when (intent) {
            SignInIntent.SignInClicked -> signIn()
        }
    }

    // Once, when the screen opens. After that the field belongs to the user.
    private suspend fun prefillEmail() {
        val email = authRepository.observeExpiredSessionEmail().first() ?: return
        if (emailField.text.isEmpty()) emailField.setTextAndPlaceCursorAtEnd(email)
    }

    private fun validateFields(): SignInValidation =
        validateSignInUseCase(email = emailField.text.toString().trim(), password = passwordField.text.toString())

    private fun signIn() {
        if (localState.value.isSigningIn) return
        updateState { copy(showFieldErrors = true, error = null) }
        if (!validateFields().isValid) return

        updateState { copy(isSigningIn = true) }
        viewModelScope.launch {
            val result = signInUseCase(emailField.text.toString().trim(), passwordField.text.toString())
            if (result is DataResult.Error) {
                updateState { copy(isSigningIn = false, error = result.exception.toSignInMessage()) }
            }
        }
    }

    private fun DomainException.toSignInMessage(): UiText = when (this) {
        is UnauthorizedException -> UiText.Resource(R.string.auth_error_wrong_credentials)

        is NoConnectionException,
        is ServerErrorException,
        is NotFoundException,
        is ConflictException,
        is BadRequestException,
        is InternalErrorException,
        -> toUiText()
    }

    private companion object {
        const val KEY_EMAIL = "email"
    }
}
