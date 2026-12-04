package com.sample.tasks.feature.tasks.presentation.taskedit

import com.sample.tasks.feature.tasks.domain.model.Priority
import java.time.LocalDate

data class TaskDraft(
    val title: String,
    val note: String,
    val categoryId: String?,
    val priority: Priority,
    val dueDate: LocalDate?,
)
