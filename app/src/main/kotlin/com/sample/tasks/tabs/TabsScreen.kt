package com.sample.tasks.tabs

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.sample.tasks.core.presentation.navigation.Navigator

@Composable
fun TabsScreen(navigator: Navigator, entryProvider: (NavKey) -> NavEntry<NavKey>) {
    // Each tab keeps its own decorated entries, so its screens keep their state while another tab is shown.
    val entriesByTab = navigator.tabStacks.mapValues { (tab, stack) ->
        key(tab) {
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider,
            )
        }
    }
    // Back from the root of another tab returns to the start tab, then leaves the app.
    val visibleTabs = listOf(navigator.startTab, navigator.selectedTab).distinct()

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            TopLevelDestination.entries.forEach { destination ->
                item(
                    selected = navigator.selectedTab == destination.key,
                    onClick = { navigator.navigate(destination.key) },
                    icon = { Icon(imageVector = destination.icon, contentDescription = null) },
                    label = { Text(text = stringResource(destination.labelRes)) },
                )
            }
        },
    ) {
        NavDisplay(
            entries = visibleTabs.flatMap { entriesByTab.getValue(it) },
            onBack = navigator::goBack,
        )
    }
}
