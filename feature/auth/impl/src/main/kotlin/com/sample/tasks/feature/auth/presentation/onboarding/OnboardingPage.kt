package com.sample.tasks.feature.auth.presentation.onboarding

import androidx.annotation.StringRes
import com.sample.tasks.feature.auth.R

class OnboardingPage(@param:StringRes val titleRes: Int, @param:StringRes val textRes: Int)

val onboardingPages = listOf(
    OnboardingPage(titleRes = R.string.auth_title_onboarding_offline, textRes = R.string.auth_text_onboarding_offline),
    OnboardingPage(
        titleRes = R.string.auth_title_onboarding_organise,
        textRes = R.string.auth_text_onboarding_organise,
    ),
    OnboardingPage(titleRes = R.string.auth_title_onboarding_sync, textRes = R.string.auth_text_onboarding_sync),
)
