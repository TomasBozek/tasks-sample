package com.sample.tasks.feature.settings.presentation.settings

sealed interface SettingsIntent {
    data object AppearanceClicked : SettingsIntent

    data object DevToolsClicked : SettingsIntent

    data object AboutClicked : SettingsIntent

    data object SignOutClicked : SettingsIntent

    data object SignOutConfirmed : SettingsIntent

    data object SignOutDismissed : SettingsIntent
}
