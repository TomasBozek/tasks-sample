package com.sample.tasks.fakebackend

import com.sample.tasks.feature.devtools.api.ServerSimulationControls
import com.sample.tasks.feature.devtools.api.ServerSimulationSettings
import com.sample.tasks.feature.devtools.api.SimulatedFailure
import com.sample.tasks.feature.devtools.api.SimulatedLatency
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

internal class FakeBackendSimulationControls(initial: ServerSimulationSettings = ServerSimulationSettings()) :
    ServerSimulationControls {

    private val settings = MutableStateFlow(initial)

    val current: StateFlow<ServerSimulationSettings> = settings

    override fun observeSettings(): Flow<ServerSimulationSettings> = settings

    override fun setLatency(latency: SimulatedLatency) {
        settings.update { it.copy(latency = latency) }
    }

    override fun setFailure(failure: SimulatedFailure) {
        settings.update { it.copy(failure = failure) }
    }
}
