package com.sample.tasks.feature.settings.di

import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import com.sample.tasks.core.presentation.navigation.EntryProviderInstaller
import com.sample.tasks.feature.settings.api.RemoteConfigRepository
import com.sample.tasks.feature.settings.api.SettingsRepository
import com.sample.tasks.feature.settings.data.LanguageRepositoryImpl
import com.sample.tasks.feature.settings.data.RemoteConfigLocalDataSource
import com.sample.tasks.feature.settings.data.RemoteConfigRemoteDataSource
import com.sample.tasks.feature.settings.data.RemoteConfigRepositoryImpl
import com.sample.tasks.feature.settings.data.SettingsLocalDataSource
import com.sample.tasks.feature.settings.data.SettingsRepositoryImpl
import com.sample.tasks.feature.settings.data.local.DataStoreSettingsLocalDataSource
import com.sample.tasks.feature.settings.data.local.InMemoryRemoteConfigLocalDataSource
import com.sample.tasks.feature.settings.data.local.SettingsSerializer
import com.sample.tasks.feature.settings.data.local.StoredSettings
import com.sample.tasks.feature.settings.data.remote.RemoteConfigApi
import com.sample.tasks.feature.settings.data.remote.RetrofitRemoteConfigRemoteDataSource
import com.sample.tasks.feature.settings.domain.LanguageRepository
import com.sample.tasks.feature.settings.domain.usecase.SignOutUseCase
import com.sample.tasks.feature.settings.presentation.about.AboutViewModel
import com.sample.tasks.feature.settings.presentation.about.aboutEntry
import com.sample.tasks.feature.settings.presentation.appearance.AppearanceViewModel
import com.sample.tasks.feature.settings.presentation.appearance.appearanceEntry
import com.sample.tasks.feature.settings.presentation.settings.SettingsViewModel
import com.sample.tasks.feature.settings.presentation.settings.settingsEntry
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.create

private val settingsDataStore = named("settingsDataStore")

val settingsModule = module {
    single { get<Retrofit>().create<RemoteConfigApi>() }
    factoryOf(::RetrofitRemoteConfigRemoteDataSource) bind RemoteConfigRemoteDataSource::class
    singleOf(::InMemoryRemoteConfigLocalDataSource) bind RemoteConfigLocalDataSource::class
    singleOf(::RemoteConfigRepositoryImpl) bind RemoteConfigRepository::class

    single(settingsDataStore) {
        DataStoreFactory.create(
            serializer = SettingsSerializer(get<Json>()),
            corruptionHandler = ReplaceFileCorruptionHandler { StoredSettings() },
        ) { androidContext().dataStoreFile("settings.json") }
    }
    factory<SettingsLocalDataSource> { DataStoreSettingsLocalDataSource(dataStore = get(settingsDataStore)) }
    singleOf(::SettingsRepositoryImpl) bind SettingsRepository::class
    singleOf(::LanguageRepositoryImpl) bind LanguageRepository::class

    factoryOf(::SignOutUseCase)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::AppearanceViewModel)
    viewModelOf(::AboutViewModel)

    factory<EntryProviderInstaller>(named("settings")) {
        EntryProviderInstaller { navigator ->
            settingsEntry(navigator)
            appearanceEntry(navigator)
            aboutEntry(navigator)
        }
    }
}
