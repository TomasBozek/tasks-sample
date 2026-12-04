package com.sample.tasks.fakebackend.model

import kotlinx.serialization.Serializable

@Serializable
internal data class ServerUser(val email: String, val password: String)
