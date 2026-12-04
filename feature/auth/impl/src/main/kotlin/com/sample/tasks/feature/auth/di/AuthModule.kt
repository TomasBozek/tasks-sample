package com.sample.tasks.feature.auth.di

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.sample.tasks.core.domain.session.SessionTokenProvider
import com.sample.tasks.core.presentation.navigation.EntryProviderInstaller
import com.sample.tasks.feature.auth.api.OnboardingRepository
import com.sample.tasks.feature.auth.api.SessionRepository
import com.sample.tasks.feature.auth.data.AuthRemoteDataSource
import com.sample.tasks.feature.auth.data.AuthRepositoryImpl
import com.sample.tasks.feature.auth.data.OnboardingLocalDataSource
import com.sample.tasks.feature.auth.data.OnboardingRepositoryImpl
import com.sample.tasks.feature.auth.data.SessionLocalDataSource
import com.sample.tasks.feature.auth.data.SessionTokenProviderImpl
import com.sample.tasks.feature.auth.data.local.AndroidKeystoreTokenCipher
import com.sample.tasks.feature.auth.data.local.DataStoreOnboardingLocalDataSource
import com.sample.tasks.feature.auth.data.local.DataStoreSessionLocalDataSource
import com.sample.tasks.feature.auth.data.local.TokenCipher
import com.sample.tasks.feature.auth.data.remote.AuthApi
import com.sample.tasks.feature.auth.data.remote.RetrofitAuthRemoteDataSource
import com.sample.tasks.feature.auth.domain.AuthRepository
import com.sample.tasks.feature.auth.domain.usecase.SignInUseCase
import com.sample.tasks.feature.auth.domain.usecase.ValidateSignInUseCase
import com.sample.tasks.feature.auth.presentation.onboarding.OnboardingViewModel
import com.sample.tasks.feature.auth.presentation.onboarding.onboardingEntry
import com.sample.tasks.feature.auth.presentation.signin.SignInViewModel
import com.sample.tasks.feature.auth.presentation.signin.signInEntry
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.core.scope.Scope
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.create

private val sessionDataStore = named("sessionDataStore")
private val onboardingDataStore = named("onboardingDataStore")

val authModule = module {
    single(sessionDataStore) { preferencesDataStore(name = "session") }
    single(onboardingDataStore) { preferencesDataStore(name = "onboarding") }

    single { get<Retrofit>().create<AuthApi>() }
    singleOf(::AndroidKeystoreTokenCipher) bind TokenCipher::class
    factoryOf(::RetrofitAuthRemoteDataSource) bind AuthRemoteDataSource::class
    single<SessionLocalDataSource> {
        DataStoreSessionLocalDataSource(
            dataStore = get(sessionDataStore),
            tokenCipher = get(),
            dispatcherProvider = get(),
            applicationScope = get(),
        )
    }
    factory<OnboardingLocalDataSource> { DataStoreOnboardingLocalDataSource(dataStore = get(onboardingDataStore)) }
    single {
        AuthRepositoryImpl(authRemoteDataSource = get(), sessionLocalDataSource = get(), signOutCleanups = getAll())
    } binds arrayOf(AuthRepository::class, SessionRepository::class)
    factoryOf(::SessionTokenProviderImpl) bind SessionTokenProvider::class
    singleOf(::OnboardingRepositoryImpl) bind OnboardingRepository::class

    factoryOf(::ValidateSignInUseCase)
    factoryOf(::SignInUseCase)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::SignInViewModel)

    factory<EntryProviderInstaller>(named("auth")) {
        EntryProviderInstaller {
            onboardingEntry()
            signInEntry()
        }
    }
}

private fun Scope.preferencesDataStore(name: String): DataStore<Preferences> = PreferenceDataStoreFactory.create(
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
) { androidContext().preferencesDataStoreFile(name) }
