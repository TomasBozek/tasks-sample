package com.sample.tasks.feature.settings.data

import com.sample.tasks.core.network.safeApiCall
import com.sample.tasks.feature.settings.api.RemoteConfig

class RetrofitRemoteConfigRemoteDataSource(private val remoteConfigApi: RemoteConfigApi) :
    RemoteConfigRemoteDataSource {

    override suspend fun fetchConfig(): RemoteConfig = safeApiCall { remoteConfigApi.getConfig().toDomain() }
}
