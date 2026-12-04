package com.sample.tasks.core.presentation.mvi

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

abstract class MviViewModel<State, Intent, Effect>(initialState: State) : ViewModel() {

    protected val localState = MutableStateFlow(initialState)
    open val state: StateFlow<State> = localState.asStateFlow()

    private val effectChannel = Channel<Effect>(Channel.BUFFERED)
    val effect: Flow<Effect> = effectChannel.receiveAsFlow()

    abstract fun onIntent(intent: Intent)

    protected fun updateState(update: State.() -> State) {
        localState.update(update)
    }

    protected fun sendEffect(effect: Effect) {
        effectChannel.trySend(effect)
    }
}
