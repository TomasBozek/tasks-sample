package com.sample.tasks.feature.tasks.presentation.taskdetail

import com.sample.tasks.core.presentation.text.UiText

sealed interface TaskDetailEffect {
    data object NavigateUp : TaskDetailEffect

    data class NavigateToTaskEdit(val taskId: String) : TaskDetailEffect

    data class ShowMessage(val message: UiText) : TaskDetailEffect
}
