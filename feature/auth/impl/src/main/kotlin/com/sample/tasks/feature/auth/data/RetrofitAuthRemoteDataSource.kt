package com.sample.tasks.feature.auth.data

import com.sample.tasks.core.network.safeApiCall

class RetrofitAuthRemoteDataSource(private val authApi: AuthApi) : AuthRemoteDataSource {

    override suspend fun signIn(email: String, password: String): StoredSession = safeApiCall {
        authApi.signIn(SignInRequestDto(email = email, password = password)).toStoredSession()
    }
}
