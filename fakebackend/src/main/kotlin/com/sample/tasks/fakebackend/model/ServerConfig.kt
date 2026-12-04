package com.sample.tasks.fakebackend.model

import kotlinx.serialization.Serializable

@Serializable
internal data class ServerConfig(val maxTitleLength: Int, val supportUrl: String)
