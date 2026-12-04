package com.sample.tasks.feature.auth.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun signIn(@Body body: SignInRequestDto): SignInResponseDto
}
