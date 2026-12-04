package com.sample.tasks.feature.devtools.presentation.devtools

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.sample.tasks.core.presentation.mvi.EffectCollector
import com.sample.tasks.core.presentation.navigation.Navigator
import com.sample.tasks.feature.devtools.api.DevToolsKey
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.devToolsEntry(navigator: Navigator) {
    entry<DevToolsKey> {
        val viewModel: DevToolsViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        DevToolsScreen(state = state, onIntent = viewModel::onIntent)

        EffectCollector(viewModel.effect) { effect ->
            when (effect) {
                DevToolsEffect.NavigateUp -> navigator.goBack()
            }
        }
    }
}
