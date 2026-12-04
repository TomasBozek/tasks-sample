package com.sample.tasks.feature.settings.presentation.appearance

import com.sample.tasks.feature.settings.api.ThemeMode
import com.sample.tasks.feature.settings.domain.model.AppLanguage

data class AppearanceState(val themeMode: ThemeMode = ThemeMode.SYSTEM, val language: AppLanguage = AppLanguage.SYSTEM)
