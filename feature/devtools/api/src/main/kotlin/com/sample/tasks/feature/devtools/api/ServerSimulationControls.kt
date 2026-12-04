package com.sample.tasks.feature.devtools.api

import kotlinx.coroutines.flow.Flow

interface ServerSimulationControls {
    fun observeSettings(): Flow<ServerSimulationSettings>

    fun setLatency(latency: SimulatedLatency)

    fun setFailure(failure: SimulatedFailure)
}
