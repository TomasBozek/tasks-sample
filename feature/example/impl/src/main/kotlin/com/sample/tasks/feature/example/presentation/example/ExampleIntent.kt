package com.sample.tasks.feature.example.presentation.example

sealed interface ExampleIntent {
    data object AddClicked : ExampleIntent

    data class ItemClicked(val itemId: String) : ExampleIntent

    data object RetryClicked : ExampleIntent
}
