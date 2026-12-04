package com.sample.tasks.core.domain.error

class ServerErrorException(cause: Throwable? = null) : DomainException(cause)
