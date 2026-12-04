package com.sample.tasks.core.presentation.navigation

import androidx.compose.runtime.mutableIntStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigatorTest {

    private val navigator = Navigator(
        rootBackStack = NavBackStack(TabsKey),
        tabBackStacks = mapOf(
            TasksTab to NavBackStack<NavKey>(TasksTab),
            SettingsTab to NavBackStack<NavKey>(SettingsTab),
        ),
        tabsKey = TabsKey,
        selectedTabIndex = mutableIntStateOf(0),
    )

    @Test
    fun `each tab keeps its own stack`() {
        navigator.navigate(DetailKey)

        navigator.navigate(SettingsTab)
        navigator.navigate(TasksTab)

        assertEquals(DetailKey, navigator.currentKey)
    }

    @Test
    fun `back at the root of another tab returns to the start tab`() {
        navigator.navigate(SettingsTab)

        navigator.goBack()

        assertEquals(TasksTab, navigator.selectedTab)
    }

    @Test
    fun `selecting the current tab again returns to its first screen`() {
        navigator.navigate(DetailKey)

        navigator.navigate(TasksTab)

        assertEquals(TasksTab, navigator.currentKey)
    }

    @Test
    fun `replacing the stack clears every tab`() {
        navigator.navigate(DetailKey)
        navigator.navigate(SettingsTab)

        navigator.replaceStack(SignInKey)

        assertEquals(listOf(SignInKey), navigator.rootStack)
        assertEquals(listOf(TasksTab), navigator.tabStacks.getValue(TasksTab))
        assertEquals(TasksTab, navigator.selectedTab)
    }

    @Test
    fun `the same screen is not opened twice on top of itself`() {
        navigator.navigate(DetailKey)
        navigator.navigate(DetailKey)

        navigator.goBack()

        assertEquals(TasksTab, navigator.currentKey)
    }

    @Test
    fun `a full screen key opens above the tabs and back returns to the tab`() {
        navigator.navigate(DetailKey)

        navigator.navigate(EditKey)

        assertEquals(listOf(TabsKey, EditKey), navigator.rootStack)
        assertEquals(EditKey, navigator.currentKey)

        navigator.goBack()

        assertEquals(listOf<NavKey>(TabsKey), navigator.rootStack)
        assertEquals(DetailKey, navigator.currentKey)
    }

    private data object TabsKey : NavKey

    private data object SignInKey : NavKey

    private data object TasksTab : NavKey

    private data object SettingsTab : NavKey

    private data object DetailKey : NavKey

    private data object EditKey : FullScreenKey
}
