package com.sample.tasks.feature.auth.presentation.onboarding

import androidx.lifecycle.viewModelScope
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.presentation.error.toUiText
import com.sample.tasks.core.presentation.mvi.MviViewModel
import com.sample.tasks.feature.auth.api.OnboardingRepository
import kotlinx.coroutines.launch

class OnboardingViewModel(private val onboardingRepository: OnboardingRepository) :
    MviViewModel<OnboardingState, OnboardingIntent, OnboardingEffect>(OnboardingState()) {

    override fun onIntent(intent: OnboardingIntent) {
        when (intent) {
            OnboardingIntent.SkipClicked,
            OnboardingIntent.GetStartedClicked,
            -> finish()
        }
    }

    private fun finish() {
        if (localState.value.isFinishing) return
        updateState { copy(isFinishing = true) }
        viewModelScope.launch {
            val result = onboardingRepository.finishOnboarding()
            if (result is DataResult.Error) {
                updateState { copy(isFinishing = false) }
                sendEffect(OnboardingEffect.ShowMessage(result.exception.toUiText()))
            }
        }
    }
}
