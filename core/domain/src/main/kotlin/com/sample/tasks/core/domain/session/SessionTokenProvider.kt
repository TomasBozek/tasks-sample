package com.sample.tasks.core.domain.session

interface SessionTokenProvider {
    val token: String?

    fun onUnauthorized(rejectedToken: String)
}
