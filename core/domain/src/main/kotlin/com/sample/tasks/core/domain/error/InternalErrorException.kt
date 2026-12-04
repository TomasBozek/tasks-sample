package com.sample.tasks.core.domain.error

class InternalErrorException(cause: Throwable? = null) : DomainException(cause)
