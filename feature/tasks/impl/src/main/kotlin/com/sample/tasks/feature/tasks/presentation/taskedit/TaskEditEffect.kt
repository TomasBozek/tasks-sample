package com.sample.tasks.feature.tasks.presentation.taskedit

import com.sample.tasks.core.presentation.text.UiText

sealed interface TaskEditEffect {
    data object NavigateUp : TaskEditEffect

    data class ShowMessage(val message: UiText) : TaskEditEffect
}
