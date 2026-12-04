package com.sample.tasks.fakebackend.di

import com.sample.tasks.fakebackend.FakeBackendInterceptor
import com.sample.tasks.fakebackend.FakeBackendSimulationControls
import com.sample.tasks.fakebackend.FakeBackendStore
import com.sample.tasks.feature.devtools.api.ServerSimulationControls
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.bind
import org.koin.dsl.module
import java.io.File

// The server's own Json, so a change to the app's parser never changes what the server stores and sends.
private val fakeBackendJson = Json { ignoreUnknownKeys = true }

val fakeBackendModule = module {
    single {
        FakeBackendStore(
            file = File(androidContext().noBackupFilesDir, "fakebackend/state.json"),
            json = fakeBackendJson,
        )
    }
    single { FakeBackendSimulationControls() } bind ServerSimulationControls::class
    factory { FakeBackendInterceptor(store = get(), controls = get(), json = fakeBackendJson) } bind Interceptor::class
}
