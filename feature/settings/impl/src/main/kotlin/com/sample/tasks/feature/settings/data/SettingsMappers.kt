package com.sample.tasks.feature.settings.data

import com.sample.tasks.feature.settings.api.Settings
import com.sample.tasks.feature.settings.api.ThemeMode
import com.sample.tasks.feature.settings.data.local.StoredSettings

fun StoredSettings.toDomain(): Settings = Settings(
    themeMode = ThemeMode.entries.find { it.name == themeMode } ?: ThemeMode.SYSTEM,
)
