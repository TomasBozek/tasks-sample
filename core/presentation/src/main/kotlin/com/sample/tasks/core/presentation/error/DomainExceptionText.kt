package com.sample.tasks.core.presentation.error

import com.sample.tasks.core.domain.error.BadRequestException
import com.sample.tasks.core.domain.error.ConflictException
import com.sample.tasks.core.domain.error.DomainException
import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.core.domain.error.NoConnectionException
import com.sample.tasks.core.domain.error.NotFoundException
import com.sample.tasks.core.domain.error.ServerErrorException
import com.sample.tasks.core.domain.error.UnauthorizedException
import com.sample.tasks.core.presentation.R
import com.sample.tasks.core.presentation.text.UiText

fun DomainException.toUiText(): UiText = UiText.Resource(
    when (this) {
        is NoConnectionException -> R.string.common_error_no_connection
        is ServerErrorException -> R.string.common_error_server
        is UnauthorizedException -> R.string.common_error_session_expired
        is NotFoundException -> R.string.common_error_not_found
        is ConflictException -> R.string.common_error_conflict
        is BadRequestException, is InternalErrorException -> R.string.common_error_unexpected
    },
)
