package com.sample.tasks.feature.example.presentation.example

import com.sample.tasks.core.presentation.text.UiText

sealed interface ExampleEffect {
    data class ShowMessage(val message: UiText) : ExampleEffect
}
