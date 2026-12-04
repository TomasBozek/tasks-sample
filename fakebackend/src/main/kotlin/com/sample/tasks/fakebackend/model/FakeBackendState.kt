package com.sample.tasks.fakebackend.model

import kotlinx.serialization.Serializable

@Serializable
internal data class FakeBackendState(
    val users: List<ServerUser>,
    val sessions: Map<String, String> = emptyMap(),
    val categories: List<ServerCategory> = emptyList(),
    val tasks: List<ServerTask> = emptyList(),
    // Task id to the token of the session that wrote the task's current version.
    val taskWriters: Map<String, String> = emptyMap(),
)
