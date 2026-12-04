package com.sample.tasks.feature.example.presentation.example

import com.sample.tasks.core.presentation.text.UiText
import com.sample.tasks.feature.example.domain.model.ExampleItem

data class ExampleState(val content: ExampleContent = ExampleContent.Loading)

sealed interface ExampleContent {
    data object Loading : ExampleContent

    data class Items(val items: List<ExampleItem>) : ExampleContent

    data object Empty : ExampleContent

    data class Error(val message: UiText) : ExampleContent
}
