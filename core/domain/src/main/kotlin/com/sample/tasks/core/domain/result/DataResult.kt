package com.sample.tasks.core.domain.result

import com.sample.tasks.core.domain.error.DomainException

sealed interface DataResult<out T> {
    data class Success<out T>(val data: T) : DataResult<T>

    data class Error(val exception: DomainException) : DataResult<Nothing>
}
