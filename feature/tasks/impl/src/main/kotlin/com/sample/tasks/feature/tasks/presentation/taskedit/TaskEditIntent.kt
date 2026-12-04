package com.sample.tasks.feature.tasks.presentation.taskedit

import com.sample.tasks.feature.tasks.domain.model.Priority
import java.time.LocalDate

sealed interface TaskEditIntent {
    data object CategoryClicked : TaskEditIntent

    data class CategorySelected(val categoryId: String?) : TaskEditIntent

    data object CategoryDialogDismissed : TaskEditIntent

    data class PrioritySelected(val priority: Priority) : TaskEditIntent

    data object DueDateClicked : TaskEditIntent

    data class DueDateSelected(val dueDate: LocalDate?) : TaskEditIntent

    data object DatePickerDismissed : TaskEditIntent

    data object SaveClicked : TaskEditIntent

    data object BackClicked : TaskEditIntent

    data object DiscardConfirmed : TaskEditIntent

    data object DiscardDismissed : TaskEditIntent
}
