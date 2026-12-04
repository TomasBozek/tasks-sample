package com.sample.tasks.core.testing

import com.sample.tasks.core.domain.analytics.Analytics
import com.sample.tasks.core.domain.analytics.AnalyticsEvent

class FakeAnalytics : Analytics {

    override fun logEvent(event: AnalyticsEvent) = Unit
}
