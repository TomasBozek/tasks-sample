package com.sample.tasks.feature.auth.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SignInResponseDto(@SerialName("token") val token: String, @SerialName("email") val email: String)
