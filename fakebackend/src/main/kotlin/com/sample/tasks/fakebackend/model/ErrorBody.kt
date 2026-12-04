package com.sample.tasks.fakebackend.model

import kotlinx.serialization.Serializable

@Serializable
internal data class ErrorBody(val code: String, val message: String)
