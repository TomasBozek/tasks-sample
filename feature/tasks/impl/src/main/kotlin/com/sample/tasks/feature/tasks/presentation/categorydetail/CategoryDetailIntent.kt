package com.sample.tasks.feature.tasks.presentation.categorydetail

sealed interface CategoryDetailIntent {
    data class TaskClicked(val taskId: String) : CategoryDetailIntent

    data class CompletedToggled(val taskId: String, val isCompleted: Boolean) : CategoryDetailIntent

    data object AddClicked : CategoryDetailIntent

    data object BackClicked : CategoryDetailIntent

    data object Refreshed : CategoryDetailIntent
}
