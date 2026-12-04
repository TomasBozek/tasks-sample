package com.sample.tasks.feature.tasks.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TaskUpsertDto(
    @SerialName("title") val title: String,
    @SerialName("note") val note: String,
    @SerialName("categoryId") val categoryId: String?,
    @SerialName("priority") val priority: String,
    @SerialName("dueDate") val dueDate: String?,
    @SerialName("isCompleted") val isCompleted: Boolean,
    @SerialName("version") val version: Int?,
)
