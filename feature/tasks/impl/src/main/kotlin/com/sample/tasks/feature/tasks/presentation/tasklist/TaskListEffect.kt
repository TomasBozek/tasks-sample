package com.sample.tasks.feature.tasks.presentation.tasklist

import com.sample.tasks.core.presentation.text.UiText

sealed interface TaskListEffect {
    data class NavigateToTaskDetail(val taskId: String) : TaskListEffect

    data object NavigateToNewTask : TaskListEffect

    data class ShowMessage(val message: UiText) : TaskListEffect
}
