package com.sample.tasks.feature.tasks.presentation.taskdetail

sealed interface TaskDetailIntent {
    data object BackClicked : TaskDetailIntent

    data object EditClicked : TaskDetailIntent

    data class CompletedToggled(val isCompleted: Boolean) : TaskDetailIntent

    data object MenuClicked : TaskDetailIntent

    data object MenuDismissed : TaskDetailIntent

    data object DeleteClicked : TaskDetailIntent

    data object DeleteConfirmed : TaskDetailIntent

    data object DeleteDismissed : TaskDetailIntent

    data object ChangedElsewhereDismissed : TaskDetailIntent
}
