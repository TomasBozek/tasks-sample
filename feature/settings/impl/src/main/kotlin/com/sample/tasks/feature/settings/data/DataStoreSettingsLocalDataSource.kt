package com.sample.tasks.feature.settings.data

import androidx.datastore.core.DataStore
import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.feature.settings.api.Settings
import com.sample.tasks.feature.settings.api.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException

class DataStoreSettingsLocalDataSource(private val dataStore: DataStore<StoredSettings>) : SettingsLocalDataSource {

    override fun observeSettings(): Flow<Settings> = dataStore.data.map { it.toDomain() }

    override suspend fun saveThemeMode(themeMode: ThemeMode) {
        try {
            dataStore.updateData { it.copy(themeMode = themeMode.name) }
        } catch (exception: IOException) {
            throw InternalErrorException(cause = exception)
        }
    }
}
