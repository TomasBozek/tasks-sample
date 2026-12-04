package com.sample.tasks.core.domain.error

sealed class DomainException(cause: Throwable? = null) : Exception(cause)
