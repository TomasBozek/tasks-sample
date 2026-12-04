package com.sample.tasks.feature.devtools.api

data class ServerSimulationSettings(
    val latency: SimulatedLatency = SimulatedLatency.SHORT,
    val failure: SimulatedFailure = SimulatedFailure.NONE,
)
