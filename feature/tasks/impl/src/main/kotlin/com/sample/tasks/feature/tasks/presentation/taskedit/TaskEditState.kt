package com.sample.tasks.feature.tasks.presentation.taskedit

import androidx.compose.foundation.text.input.TextFieldState
import com.sample.tasks.core.presentation.text.UiText
import com.sample.tasks.feature.settings.api.RemoteConfig
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.Priority
import java.time.LocalDate

data class TaskEditState(
    val content: TaskEditContent = TaskEditContent.Loading,
    val isNew: Boolean = true,
    val titleField: TextFieldState = TextFieldState(),
    val noteField: TextFieldState = TextFieldState(),
    val categoryId: String? = null,
    val priority: Priority = Priority.NORMAL,
    val dueDate: LocalDate? = null,
    val original: TaskDraft? = null,
    val categories: List<Category> = emptyList(),
    val maxTitleLength: Int = RemoteConfig.DEFAULT.maxTitleLength,
    val titleError: UiText? = null,
    val showTitleError: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val showCategoryDialog: Boolean = false,
    val showDatePicker: Boolean = false,
    val showDiscardDialog: Boolean = false,
) {
    val draft: TaskDraft
        get() = TaskDraft(
            title = titleField.text.toString(),
            note = noteField.text.toString(),
            categoryId = categoryId,
            priority = priority,
            dueDate = dueDate,
        )

    val hasChanges: Boolean get() = original != null && draft != original

    val category: Category? get() = categories.find { it.id == categoryId }
}

sealed interface TaskEditContent {
    data object Loading : TaskEditContent

    data object Form : TaskEditContent

    data object NotFound : TaskEditContent
}
