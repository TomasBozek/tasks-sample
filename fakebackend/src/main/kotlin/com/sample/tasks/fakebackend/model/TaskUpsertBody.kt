package com.sample.tasks.fakebackend.model

import kotlinx.serialization.Serializable

@Serializable
internal data class TaskUpsertBody(
    val title: String,
    val note: String,
    val categoryId: String?,
    val priority: String,
    val dueDate: String?,
    val isCompleted: Boolean,
    val version: Int?,
)
