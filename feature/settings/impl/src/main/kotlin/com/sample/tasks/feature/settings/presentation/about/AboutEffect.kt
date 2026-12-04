package com.sample.tasks.feature.settings.presentation.about

sealed interface AboutEffect {
    data class OpenUrl(val url: String) : AboutEffect

    data object NavigateUp : AboutEffect
}
