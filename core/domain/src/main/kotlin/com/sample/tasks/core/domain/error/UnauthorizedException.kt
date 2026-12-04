package com.sample.tasks.core.domain.error

class UnauthorizedException(cause: Throwable? = null) : DomainException(cause)
