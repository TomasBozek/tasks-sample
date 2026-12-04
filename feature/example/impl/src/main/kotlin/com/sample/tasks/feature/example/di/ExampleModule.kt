package com.sample.tasks.feature.example.di

import com.sample.tasks.core.presentation.navigation.EntryProviderInstaller
import com.sample.tasks.feature.example.data.ExampleLocalDataSource
import com.sample.tasks.feature.example.data.ExampleRepositoryImpl
import com.sample.tasks.feature.example.data.local.InMemoryExampleLocalDataSource
import com.sample.tasks.feature.example.domain.ExampleRepository
import com.sample.tasks.feature.example.presentation.example.ExampleViewModel
import com.sample.tasks.feature.example.presentation.example.exampleEntry
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val exampleModule = module {
    singleOf(::InMemoryExampleLocalDataSource) bind ExampleLocalDataSource::class
    singleOf(::ExampleRepositoryImpl) bind ExampleRepository::class
    viewModelOf(::ExampleViewModel)

    factory<EntryProviderInstaller>(named("example")) {
        EntryProviderInstaller { exampleEntry() }
    }
}
