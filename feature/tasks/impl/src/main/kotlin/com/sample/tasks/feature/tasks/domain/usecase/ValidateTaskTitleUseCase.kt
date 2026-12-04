package com.sample.tasks.feature.tasks.domain.usecase

import com.sample.tasks.feature.tasks.domain.model.TitleError

class ValidateTaskTitleUseCase {

    // The title is checked as it will be saved, without the spaces around it.
    operator fun invoke(title: String, maxLength: Int): TitleError? = when {
        title.isBlank() -> TitleError.EMPTY
        title.trim().length > maxLength -> TitleError.TOO_LONG
        else -> null
    }
}
