package com.sample.tasks.feature.settings.data

import com.sample.tasks.feature.settings.api.RemoteConfig

interface RemoteConfigRemoteDataSource {
    suspend fun fetchConfig(): RemoteConfig
}
