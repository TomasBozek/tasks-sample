package com.sample.tasks.core.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

fun interface EntryProviderInstaller {
    fun EntryProviderScope<NavKey>.install(navigator: Navigator)
}
