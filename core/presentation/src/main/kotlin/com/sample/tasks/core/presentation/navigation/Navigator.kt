package com.sample.tasks.core.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack

class Navigator(
    private val rootBackStack: NavBackStack<NavKey>,
    private val tabBackStacks: Map<NavKey, NavBackStack<NavKey>>,
    private val tabsKey: NavKey,
    private val selectedTabIndex: MutableIntState,
) {

    val rootStack: List<NavKey> = rootBackStack
    val tabStacks: Map<NavKey, List<NavKey>> = tabBackStacks

    private val tabs = tabBackStacks.keys.toList()

    val startTab: NavKey = tabs.first()
    val selectedTab: NavKey get() = tabs[selectedTabIndex.intValue]

    val currentKey: NavKey?
        get() {
            val rootKey = rootBackStack.lastOrNull()
            return if (rootKey == tabsKey) tabBackStacks.getValue(selectedTab).lastOrNull() else rootKey
        }

    fun navigate(key: NavKey) {
        when {
            key is FullScreenKey || rootBackStack.lastOrNull() != tabsKey -> rootBackStack.addIfNotOnTop(key)
            key in tabBackStacks -> selectTab(key)
            else -> tabBackStacks.getValue(selectedTab).addIfNotOnTop(key)
        }
    }

    fun goBack() {
        val tabStack = tabBackStacks.getValue(selectedTab)
        when {
            rootBackStack.size > 1 -> rootBackStack.removeLastOrNull()
            rootBackStack.lastOrNull() != tabsKey -> Unit
            tabStack.size > 1 -> tabStack.removeLastOrNull()
            selectedTab != startTab -> selectedTabIndex.intValue = 0
        }
    }

    fun replaceStack(key: NavKey) {
        rootBackStack.clear()
        rootBackStack.add(key)
        tabBackStacks.values.forEach { stack -> stack.popToFirst() }
        selectedTabIndex.intValue = 0
    }

    private fun selectTab(tab: NavKey) {
        if (tab == selectedTab) {
            tabBackStacks.getValue(tab).popToFirst()
        } else {
            selectedTabIndex.intValue = tabs.indexOf(tab)
        }
    }

    private fun NavBackStack<NavKey>.addIfNotOnTop(key: NavKey) {
        if (lastOrNull() != key) add(key)
    }

    private fun NavBackStack<NavKey>.popToFirst() {
        while (size > 1) removeLastOrNull()
    }
}

@Composable
fun rememberNavigator(startKey: NavKey, tabsKey: NavKey, tabKeys: List<NavKey>): Navigator {
    val rootStack = rememberNavBackStack(startKey)
    val tabStacks = tabKeys.associateWith { rememberNavBackStack(it) }
    val selectedTabIndex = rememberSaveable { mutableIntStateOf(0) }
    return remember(rootStack, selectedTabIndex) {
        Navigator(
            rootBackStack = rootStack,
            tabBackStacks = tabStacks,
            tabsKey = tabsKey,
            selectedTabIndex = selectedTabIndex,
        )
    }
}
