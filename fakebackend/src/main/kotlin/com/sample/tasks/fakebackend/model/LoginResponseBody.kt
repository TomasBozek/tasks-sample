package com.sample.tasks.fakebackend.model

import kotlinx.serialization.Serializable

@Serializable
internal data class LoginResponseBody(val token: String, val email: String)
