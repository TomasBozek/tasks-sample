package com.sample.tasks.core.domain.analytics

interface Analytics {
    fun logEvent(event: AnalyticsEvent)
}
