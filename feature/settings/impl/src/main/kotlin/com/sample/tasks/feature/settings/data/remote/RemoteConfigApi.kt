package com.sample.tasks.feature.settings.data.remote

import retrofit2.http.GET

interface RemoteConfigApi {
    @GET("config")
    suspend fun getConfig(): RemoteConfigDto
}
