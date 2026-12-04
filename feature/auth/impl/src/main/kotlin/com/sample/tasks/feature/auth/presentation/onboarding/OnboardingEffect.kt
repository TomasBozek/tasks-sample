package com.sample.tasks.feature.auth.presentation.onboarding

import com.sample.tasks.core.presentation.text.UiText

sealed interface OnboardingEffect {
    data class ShowMessage(val message: UiText) : OnboardingEffect
}
