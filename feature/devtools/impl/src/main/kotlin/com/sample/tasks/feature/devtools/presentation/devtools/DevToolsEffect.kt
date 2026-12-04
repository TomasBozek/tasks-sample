package com.sample.tasks.feature.devtools.presentation.devtools

sealed interface DevToolsEffect {
    data object NavigateUp : DevToolsEffect
}
