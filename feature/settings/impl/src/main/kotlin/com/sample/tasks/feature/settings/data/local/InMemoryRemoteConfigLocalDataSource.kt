package com.sample.tasks.feature.settings.data.local

import com.sample.tasks.feature.settings.data.RemoteConfigLocalDataSource
import com.sample.tasks.feature.settings.data.model.CachedRemoteConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class InMemoryRemoteConfigLocalDataSource : RemoteConfigLocalDataSource {

    private val config = MutableStateFlow<CachedRemoteConfig?>(null)

    override fun observeConfig(): Flow<CachedRemoteConfig?> = config

    override suspend fun saveConfig(config: CachedRemoteConfig) {
        this.config.value = config
    }
}
