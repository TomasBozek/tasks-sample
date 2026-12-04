package com.sample.tasks.feature.settings.presentation.settings

import com.sample.tasks.core.presentation.text.UiText

sealed interface SettingsEffect {
    data object NavigateToAppearance : SettingsEffect

    data object NavigateToDevTools : SettingsEffect

    data object NavigateToAbout : SettingsEffect

    data class ShowMessage(val message: UiText) : SettingsEffect
}
