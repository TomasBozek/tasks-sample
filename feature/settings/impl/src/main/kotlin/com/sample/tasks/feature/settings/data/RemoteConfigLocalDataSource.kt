package com.sample.tasks.feature.settings.data

import com.sample.tasks.feature.settings.data.model.CachedRemoteConfig
import kotlinx.coroutines.flow.Flow

interface RemoteConfigLocalDataSource {
    fun observeConfig(): Flow<CachedRemoteConfig?>

    suspend fun saveConfig(config: CachedRemoteConfig)
}
