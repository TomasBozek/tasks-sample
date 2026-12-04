package com.sample.tasks.feature.devtools.presentation.devtools

import androidx.lifecycle.viewModelScope
import com.sample.tasks.core.presentation.mvi.MviViewModel
import com.sample.tasks.feature.devtools.api.ServerSimulationControls
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class DevToolsViewModel(private val serverSimulationControls: ServerSimulationControls) :
    MviViewModel<DevToolsState, DevToolsIntent, DevToolsEffect>(DevToolsState()) {

    override val state: StateFlow<DevToolsState> = combine(
        localState,
        serverSimulationControls.observeSettings(),
    ) { local, settings ->
        local.copy(settings = settings)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localState.value)

    override fun onIntent(intent: DevToolsIntent) {
        when (intent) {
            is DevToolsIntent.LatencySelected -> serverSimulationControls.setLatency(intent.latency)
            is DevToolsIntent.FailureSelected -> serverSimulationControls.setFailure(intent.failure)
            DevToolsIntent.BackClicked -> sendEffect(DevToolsEffect.NavigateUp)
        }
    }
}
