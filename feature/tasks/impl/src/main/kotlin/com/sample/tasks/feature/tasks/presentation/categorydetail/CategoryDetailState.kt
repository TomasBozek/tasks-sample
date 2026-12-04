package com.sample.tasks.feature.tasks.presentation.categorydetail

import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.presentation.component.TaskItem

data class CategoryDetailState(
    val content: CategoryDetailContent = CategoryDetailContent.Loading,
    val isRefreshing: Boolean = false,
)

sealed interface CategoryDetailContent {
    data object Loading : CategoryDetailContent

    data class Loaded(val category: Category, val openCount: Int, val completedCount: Int, val items: List<TaskItem>) :
        CategoryDetailContent

    data object NotFound : CategoryDetailContent
}
