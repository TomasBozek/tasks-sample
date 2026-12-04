package com.sample.tasks.core.domain.result

import com.sample.tasks.core.domain.error.DomainException

inline fun <T> resultOf(block: () -> T): DataResult<T> = try {
    DataResult.Success(block())
} catch (exception: DomainException) {
    DataResult.Error(exception)
}
