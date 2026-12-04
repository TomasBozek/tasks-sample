package com.sample.tasks.core.domain.error

class NotFoundException(cause: Throwable? = null) : DomainException(cause)
