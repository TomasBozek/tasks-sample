package com.sample.tasks.core.network

import com.sample.tasks.core.domain.session.SessionTokenProvider
import okhttp3.Interceptor
import okhttp3.Response

internal class AuthInterceptor(private val sessionTokenProvider: SessionTokenProvider) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = sessionTokenProvider.token
        val request = if (token != null) {
            chain.request().newBuilder().header(AUTHORIZATION_HEADER, "Bearer $token").build()
        } else {
            chain.request()
        }

        val response = chain.proceed(request)
        if (response.code == 401 && token != null) {
            sessionTokenProvider.onUnauthorized(token)
        }
        return response
    }

    companion object {
        const val AUTHORIZATION_HEADER = "Authorization"
    }
}
