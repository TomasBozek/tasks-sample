package com.sample.tasks.feature.devtools.di

import com.sample.tasks.core.presentation.navigation.EntryProviderInstaller
import com.sample.tasks.feature.devtools.presentation.devtools.DevToolsViewModel
import com.sample.tasks.feature.devtools.presentation.devtools.devToolsEntry
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val devToolsModule = module {
    viewModelOf(::DevToolsViewModel)

    factory<EntryProviderInstaller>(named("devtools")) {
        EntryProviderInstaller { navigator -> devToolsEntry(navigator) }
    }
}
