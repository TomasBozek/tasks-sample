package com.sample.tasks.feature.tasks.presentation.categorylist

import com.sample.tasks.core.presentation.text.UiText

sealed interface CategoryListEffect {
    data class NavigateToCategoryDetail(val categoryId: String) : CategoryListEffect

    data class ShowMessage(val message: UiText) : CategoryListEffect
}
