package com.sample.tasks.feature.settings.presentation.settings

data class SettingsState(
    val email: String? = null,
    val showSignOutDialog: Boolean = false,
    val hasUnsentChanges: Boolean = false,
    val isSigningOut: Boolean = false,
)
