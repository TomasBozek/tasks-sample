package com.sample.tasks.core.domain.error

class BadRequestException(cause: Throwable? = null) : DomainException(cause)
