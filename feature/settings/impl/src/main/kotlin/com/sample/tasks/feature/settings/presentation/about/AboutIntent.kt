package com.sample.tasks.feature.settings.presentation.about

sealed interface AboutIntent {
    data object SupportClicked : AboutIntent

    data object BackClicked : AboutIntent
}
