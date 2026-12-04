package com.sample.tasks.feature.tasks.presentation.taskdetail

import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.Task

data class TaskDetailState(
    val content: TaskDetailContent = TaskDetailContent.Loading,
    val showMenu: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
)

sealed interface TaskDetailContent {
    data object Loading : TaskDetailContent

    data class Loaded(val task: Task, val category: Category?) : TaskDetailContent

    data object NotFound : TaskDetailContent
}
