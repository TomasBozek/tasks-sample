package com.sample.tasks.feature.tasks.presentation.categorylist

sealed interface CategoryListIntent {
    data class CategoryClicked(val categoryId: String) : CategoryListIntent

    data object Refreshed : CategoryListIntent

    data object RetryClicked : CategoryListIntent
}
