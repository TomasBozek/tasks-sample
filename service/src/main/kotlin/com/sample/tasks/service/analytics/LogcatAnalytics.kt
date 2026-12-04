package com.sample.tasks.service.analytics

import android.util.Log
import com.sample.tasks.core.domain.analytics.Analytics
import com.sample.tasks.core.domain.analytics.AnalyticsEvent

internal class LogcatAnalytics : Analytics {

    override fun logEvent(event: AnalyticsEvent) {
        Log.d(TAG, "${event.name} ${event.parameters}")
    }

    private companion object {
        const val TAG = "Analytics"
    }
}
