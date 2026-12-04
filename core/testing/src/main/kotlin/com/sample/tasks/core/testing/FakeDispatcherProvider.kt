package com.sample.tasks.core.testing

import com.sample.tasks.core.domain.dispatcher.DispatcherProvider
import kotlinx.coroutines.CoroutineDispatcher

class FakeDispatcherProvider(dispatcher: CoroutineDispatcher) : DispatcherProvider {

    override val io: CoroutineDispatcher = dispatcher
    override val default: CoroutineDispatcher = dispatcher
}
