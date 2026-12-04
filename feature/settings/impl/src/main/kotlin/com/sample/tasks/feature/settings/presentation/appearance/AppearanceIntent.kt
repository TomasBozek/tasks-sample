package com.sample.tasks.feature.settings.presentation.appearance

import com.sample.tasks.feature.settings.api.ThemeMode
import com.sample.tasks.feature.settings.domain.model.AppLanguage

sealed interface AppearanceIntent {
    data class ThemeModeSelected(val themeMode: ThemeMode) : AppearanceIntent

    data class LanguageSelected(val language: AppLanguage) : AppearanceIntent

    data object BackClicked : AppearanceIntent
}
