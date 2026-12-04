package com.sample.tasks.fakebackend.model

import kotlinx.serialization.Serializable

@Serializable
internal data class ServerCategory(val id: String, val name: String, val color: String)
