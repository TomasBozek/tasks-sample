package com.sample.tasks.core.domain.errortracker

interface ErrorTracker {
    fun recordException(throwable: Throwable)

    fun log(message: String)
}
