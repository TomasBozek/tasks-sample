package com.sample.tasks.feature.settings.api

import com.sample.tasks.core.domain.result.DataResult
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<Settings>

    suspend fun saveThemeMode(themeMode: ThemeMode): DataResult<Unit>
}
