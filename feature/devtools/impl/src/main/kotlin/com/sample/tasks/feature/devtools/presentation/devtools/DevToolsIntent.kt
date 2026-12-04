package com.sample.tasks.feature.devtools.presentation.devtools

import com.sample.tasks.feature.devtools.api.SimulatedFailure
import com.sample.tasks.feature.devtools.api.SimulatedLatency

sealed interface DevToolsIntent {
    data class LatencySelected(val latency: SimulatedLatency) : DevToolsIntent

    data class FailureSelected(val failure: SimulatedFailure) : DevToolsIntent

    data object BackClicked : DevToolsIntent
}
