package com.sample.tasks.di

import com.sample.tasks.BuildConfigAppInfo
import com.sample.tasks.MainViewModel
import com.sample.tasks.ObserveStartKeyUseCase
import com.sample.tasks.core.domain.appinfo.AppInfo
import com.sample.tasks.core.domain.dispatcher.DispatcherProvider
import com.sample.tasks.core.network.di.networkModule
import com.sample.tasks.core.system.di.systemModule
import com.sample.tasks.fakebackend.di.fakeBackendModule
import com.sample.tasks.feature.auth.di.authModule
import com.sample.tasks.feature.devtools.di.devToolsModule
import com.sample.tasks.feature.settings.di.settingsModule
import com.sample.tasks.feature.tasks.di.tasksModule
import com.sample.tasks.service.di.serviceModule
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import timber.log.Timber

val appModule = module {
    includes(
        serviceModule,
        systemModule,
        networkModule,
        fakeBackendModule,
        authModule,
        settingsModule,
        tasksModule,
        devToolsModule,
    )

    factoryOf(::BuildConfigAppInfo) bind AppInfo::class
    single<CoroutineScope> {
        val exceptionHandler = CoroutineExceptionHandler { _, exception -> Timber.e(exception) }
        CoroutineScope(SupervisorJob() + get<DispatcherProvider>().default + exceptionHandler)
    }

    factoryOf(::ObserveStartKeyUseCase)
    viewModelOf(::MainViewModel)
}
