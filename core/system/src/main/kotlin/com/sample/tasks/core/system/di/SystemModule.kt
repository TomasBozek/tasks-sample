package com.sample.tasks.core.system.di

import com.sample.tasks.core.domain.connectivity.ConnectivityObserver
import com.sample.tasks.core.domain.dispatcher.DispatcherProvider
import com.sample.tasks.core.system.connectivity.AndroidConnectivityObserver
import com.sample.tasks.core.system.dispatcher.DispatcherProviderImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module
import java.time.Clock

val systemModule = module {
    factoryOf(::AndroidConnectivityObserver) bind ConnectivityObserver::class
    factoryOf(::DispatcherProviderImpl) bind DispatcherProvider::class
    factory<Clock> { Clock.systemDefaultZone() }
}
