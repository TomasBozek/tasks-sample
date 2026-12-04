package com.sample.tasks.feature.auth.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SignInRequestDto(@SerialName("email") val email: String, @SerialName("password") val password: String)
