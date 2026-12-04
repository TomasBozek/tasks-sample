package com.sample.tasks.feature.settings.presentation.settings

import androidx.lifecycle.viewModelScope
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.presentation.error.toUiText
import com.sample.tasks.core.presentation.mvi.MviViewModel
import com.sample.tasks.feature.auth.api.SessionRepository
import com.sample.tasks.feature.settings.domain.usecase.SignOutUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val sessionRepository: SessionRepository, private val signOutUseCase: SignOutUseCase) :
    MviViewModel<SettingsState, SettingsIntent, SettingsEffect>(SettingsState()) {

    override val state: StateFlow<SettingsState> = combine(
        localState,
        sessionRepository.observeSession(),
    ) { local, session ->
        local.copy(email = session?.email)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localState.value)

    override fun onIntent(intent: SettingsIntent) {
        when (intent) {
            SettingsIntent.AppearanceClicked -> sendEffect(SettingsEffect.NavigateToAppearance)
            SettingsIntent.DevToolsClicked -> sendEffect(SettingsEffect.NavigateToDevTools)
            SettingsIntent.AboutClicked -> sendEffect(SettingsEffect.NavigateToAbout)
            SettingsIntent.SignOutClicked -> showSignOutDialog()
            SettingsIntent.SignOutConfirmed -> signOut()
            SettingsIntent.SignOutDismissed -> updateState { copy(showSignOutDialog = false) }
        }
    }

    private fun showSignOutDialog() {
        viewModelScope.launch {
            val hasUnsentChanges = sessionRepository.hasUnsentChanges()
            updateState { copy(showSignOutDialog = true, hasUnsentChanges = hasUnsentChanges) }
        }
    }

    private fun signOut() {
        if (localState.value.isSigningOut) return
        updateState { copy(showSignOutDialog = false, isSigningOut = true) }
        viewModelScope.launch {
            val result = signOutUseCase()
            if (result is DataResult.Error) {
                updateState { copy(isSigningOut = false) }
                sendEffect(SettingsEffect.ShowMessage(result.exception.toUiText()))
            }
        }
    }
}
