package com.sample.tasks.feature.settings.api

import kotlinx.coroutines.flow.Flow

interface RemoteConfigRepository {
    fun observeConfig(): Flow<RemoteConfig>
}
