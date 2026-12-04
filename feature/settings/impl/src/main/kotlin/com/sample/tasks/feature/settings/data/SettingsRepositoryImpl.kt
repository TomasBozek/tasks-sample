package com.sample.tasks.feature.settings.data

import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.domain.result.resultOf
import com.sample.tasks.feature.settings.api.Settings
import com.sample.tasks.feature.settings.api.SettingsRepository
import com.sample.tasks.feature.settings.api.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import timber.log.Timber

class SettingsRepositoryImpl(private val settingsLocalDataSource: SettingsLocalDataSource) : SettingsRepository {

    override fun observeSettings(): Flow<Settings> = settingsLocalDataSource.observeSettings()
        .catch { exception ->
            Timber.e(exception, "Settings cannot be read")
            emit(Settings())
        }
        .distinctUntilChanged()

    override suspend fun saveThemeMode(themeMode: ThemeMode): DataResult<Unit> = resultOf {
        settingsLocalDataSource.saveThemeMode(themeMode)
    }
}
