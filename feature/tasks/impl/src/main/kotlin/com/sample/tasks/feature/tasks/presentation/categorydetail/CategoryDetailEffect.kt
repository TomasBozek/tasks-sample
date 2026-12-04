package com.sample.tasks.feature.tasks.presentation.categorydetail

import com.sample.tasks.core.presentation.text.UiText

sealed interface CategoryDetailEffect {
    data class NavigateToTaskDetail(val taskId: String) : CategoryDetailEffect

    data class NavigateToNewTask(val categoryId: String) : CategoryDetailEffect

    data object NavigateUp : CategoryDetailEffect

    data class ShowMessage(val message: UiText) : CategoryDetailEffect
}
