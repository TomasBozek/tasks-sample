package com.sample.tasks

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.sample.tasks.core.domain.analytics.Analytics
import com.sample.tasks.core.domain.analytics.AnalyticsEvent
import com.sample.tasks.core.presentation.navigation.EntryProviderInstaller
import com.sample.tasks.core.presentation.navigation.rememberNavigator
import com.sample.tasks.tabs.TabsKey
import com.sample.tasks.tabs.TabsScreen
import com.sample.tasks.tabs.TopLevelDestination

@Composable
fun TasksApp(startKey: NavKey, entryProviderInstallers: List<EntryProviderInstaller>, analytics: Analytics) {
    val navigator = rememberNavigator(
        startKey = startKey,
        tabsKey = TabsKey,
        tabKeys = TopLevelDestination.entries.map { it.key },
    )
    val currentKey = navigator.currentKey

    LaunchedEffect(startKey) {
        if (navigator.rootStack.firstOrNull() != startKey) navigator.replaceStack(startKey)
    }

    // Saved, so a rotation does not log the screen that is already shown.
    var loggedScreen by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(currentKey) {
        val screen = currentKey?.toString() ?: return@LaunchedEffect
        if (screen != loggedScreen) {
            loggedScreen = screen
            analytics.logEvent(AnalyticsEvent.ScreenView(currentKey::class.simpleName.orEmpty()))
        }
    }

    val featureEntryProvider = remember(navigator, entryProviderInstallers) {
        entryProvider<NavKey> {
            entryProviderInstallers.forEach { installer ->
                with(installer) { install(navigator) }
            }
        }
    }
    val entryProvider = remember(navigator, featureEntryProvider) {
        entryProvider(fallback = featureEntryProvider) {
            entry<TabsKey> { TabsScreen(navigator = navigator, entryProvider = featureEntryProvider) }
        }
    }

    NavDisplay(
        backStack = navigator.rootStack,
        onBack = navigator::goBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider,
    )
}
