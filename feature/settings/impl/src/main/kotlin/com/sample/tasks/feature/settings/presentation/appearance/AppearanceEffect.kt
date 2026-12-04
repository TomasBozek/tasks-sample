package com.sample.tasks.feature.settings.presentation.appearance

import com.sample.tasks.core.presentation.text.UiText

sealed interface AppearanceEffect {
    data object NavigateUp : AppearanceEffect

    data class ShowMessage(val message: UiText) : AppearanceEffect
}
