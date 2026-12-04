package com.sample.tasks.fakebackend.model

import kotlinx.serialization.Serializable

@Serializable
internal data class LoginRequestBody(val email: String, val password: String)
