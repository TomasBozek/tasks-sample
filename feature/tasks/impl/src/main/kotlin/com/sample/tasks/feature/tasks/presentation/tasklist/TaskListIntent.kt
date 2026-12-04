package com.sample.tasks.feature.tasks.presentation.tasklist

import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.domain.model.StatusFilter
import com.sample.tasks.feature.tasks.domain.model.TaskSort

sealed interface TaskListIntent {
    data class TaskClicked(val taskId: String) : TaskListIntent

    data class CompletedToggled(val taskId: String, val isCompleted: Boolean) : TaskListIntent

    data object AddClicked : TaskListIntent

    data object FilterClicked : TaskListIntent

    data object FilterSheetDismissed : TaskListIntent

    data class StatusFilterSelected(val status: StatusFilter) : TaskListIntent

    data class PriorityFilterToggled(val priority: Priority) : TaskListIntent

    data class CategoryFilterToggled(val categoryId: String) : TaskListIntent

    data object ClearFilterClicked : TaskListIntent

    data object SortClicked : TaskListIntent

    data object SortMenuDismissed : TaskListIntent

    data class SortSelected(val sort: TaskSort) : TaskListIntent

    data object Refreshed : TaskListIntent

    data object RetryClicked : TaskListIntent
}
