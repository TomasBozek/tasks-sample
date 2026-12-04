package com.sample.tasks.feature.settings.data.remote

import com.sample.tasks.core.network.safeApiCall
import com.sample.tasks.feature.settings.api.RemoteConfig
import com.sample.tasks.feature.settings.data.RemoteConfigRemoteDataSource
import com.sample.tasks.feature.settings.data.toDomain

class RetrofitRemoteConfigRemoteDataSource(private val remoteConfigApi: RemoteConfigApi) :
    RemoteConfigRemoteDataSource {

    override suspend fun fetchConfig(): RemoteConfig = safeApiCall { remoteConfigApi.getConfig().toDomain() }
}
