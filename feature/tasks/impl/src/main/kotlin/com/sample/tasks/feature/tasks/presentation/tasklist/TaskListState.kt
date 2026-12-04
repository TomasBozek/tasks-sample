package com.sample.tasks.feature.tasks.presentation.tasklist

import androidx.compose.foundation.text.input.TextFieldState
import com.sample.tasks.core.presentation.text.UiText
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.TaskFilter
import com.sample.tasks.feature.tasks.domain.model.TaskSort
import com.sample.tasks.feature.tasks.presentation.component.TaskItem

data class TaskListState(
    val content: TaskListContent = TaskListContent.Loading,
    val searchField: TextFieldState = TextFieldState(),
    val filter: TaskFilter = TaskFilter(),
    val sort: TaskSort = TaskSort.DUE_DATE,
    val categories: List<Category> = emptyList(),
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val showFilterSheet: Boolean = false,
    val showSortMenu: Boolean = false,
)

sealed interface TaskListContent {
    data object Loading : TaskListContent

    data class Tasks(val items: List<TaskItem>) : TaskListContent

    data object Empty : TaskListContent

    data object NoResults : TaskListContent

    data class Error(val message: UiText) : TaskListContent
}
