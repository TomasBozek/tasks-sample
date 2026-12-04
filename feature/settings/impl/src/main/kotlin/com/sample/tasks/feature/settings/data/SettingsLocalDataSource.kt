package com.sample.tasks.feature.settings.data

import com.sample.tasks.feature.settings.api.Settings
import com.sample.tasks.feature.settings.api.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsLocalDataSource {
    fun observeSettings(): Flow<Settings>

    suspend fun saveThemeMode(themeMode: ThemeMode)
}
