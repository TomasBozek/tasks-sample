package com.sample.tasks.feature.tasks.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TaskDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("note") val note: String? = null,
    @SerialName("categoryId") val categoryId: String? = null,
    @SerialName("priority") val priority: String? = null,
    @SerialName("dueDate") val dueDate: String? = null,
    @SerialName("isCompleted") val isCompleted: Boolean? = null,
    @SerialName("updatedAt") val updatedAt: String,
    @SerialName("version") val version: Int,
)
