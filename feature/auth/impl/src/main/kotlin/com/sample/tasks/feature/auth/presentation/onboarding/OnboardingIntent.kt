package com.sample.tasks.feature.auth.presentation.onboarding

sealed interface OnboardingIntent {
    data object SkipClicked : OnboardingIntent

    data object GetStartedClicked : OnboardingIntent
}
