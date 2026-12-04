package com.sample.tasks.fakebackend.model

import kotlinx.serialization.Serializable

@Serializable
internal data class ServerTask(
    val id: String,
    val title: String,
    val note: String,
    val categoryId: String?,
    val priority: String,
    val dueDate: String?,
    val isCompleted: Boolean,
    val updatedAt: String,
    val version: Int,
)
