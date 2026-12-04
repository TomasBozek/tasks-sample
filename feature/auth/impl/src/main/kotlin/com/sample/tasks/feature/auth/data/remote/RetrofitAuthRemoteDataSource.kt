package com.sample.tasks.feature.auth.data.remote

import com.sample.tasks.core.network.safeApiCall
import com.sample.tasks.feature.auth.data.AuthRemoteDataSource
import com.sample.tasks.feature.auth.data.model.StoredSession
import com.sample.tasks.feature.auth.data.toStoredSession

class RetrofitAuthRemoteDataSource(private val authApi: AuthApi) : AuthRemoteDataSource {

    override suspend fun signIn(email: String, password: String): StoredSession = safeApiCall {
        authApi.signIn(SignInRequestDto(email = email, password = password)).toStoredSession()
    }
}
