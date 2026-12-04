package com.sample.tasks.feature.tasks.presentation.categorylist

import com.sample.tasks.core.presentation.text.UiText

data class CategoryListState(
    val content: CategoryListContent = CategoryListContent.Loading,
    val isRefreshing: Boolean = false,
)

sealed interface CategoryListContent {
    data object Loading : CategoryListContent

    data class Categories(val items: List<CategorySummary>) : CategoryListContent

    data object Empty : CategoryListContent

    data class Error(val message: UiText) : CategoryListContent
}
