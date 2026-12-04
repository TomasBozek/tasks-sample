package com.sample.tasks.core.domain.analytics

sealed interface AnalyticsEvent {
    val name: String
    val parameters: Map<String, String>

    data class ScreenView(val screenName: String) : AnalyticsEvent {
        override val name: String = "screen_view"
        override val parameters: Map<String, String> = mapOf("screen_name" to screenName)
    }

    data object TaskCreated : AnalyticsEvent {
        override val name: String = "task_created"
        override val parameters: Map<String, String> = emptyMap()
    }

    data object TaskCompleted : AnalyticsEvent {
        override val name: String = "task_completed"
        override val parameters: Map<String, String> = emptyMap()
    }

    data object SignedIn : AnalyticsEvent {
        override val name: String = "signed_in"
        override val parameters: Map<String, String> = emptyMap()
    }

    data object SignedOut : AnalyticsEvent {
        override val name: String = "signed_out"
        override val parameters: Map<String, String> = emptyMap()
    }
}
