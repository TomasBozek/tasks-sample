package com.sample.tasks.feature.settings.data

import kotlinx.coroutines.flow.Flow

interface RemoteConfigLocalDataSource {
    fun observeConfig(): Flow<CachedRemoteConfig?>

    suspend fun saveConfig(config: CachedRemoteConfig)
}
