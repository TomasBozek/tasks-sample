package com.sample.tasks.feature.tasks.domain.model

import java.time.Instant
import java.time.LocalDate

data class Task(
    val id: String,
    val title: String,
    val note: String,
    val categoryId: String?,
    val priority: Priority,
    val dueDate: LocalDate?,
    val isCompleted: Boolean,
    val updatedAt: Instant,
    val syncStatus: TaskSyncStatus = TaskSyncStatus.PENDING,
    val isChangedElsewhere: Boolean = false,
)
