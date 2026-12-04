package com.sample.tasks.feature.settings.presentation.settings

import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.sample.tasks.core.presentation.mvi.EffectCollector
import com.sample.tasks.core.presentation.navigation.Navigator
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.text.asString
import com.sample.tasks.feature.devtools.api.DevToolsKey
import com.sample.tasks.feature.settings.api.SettingsKey
import com.sample.tasks.feature.settings.presentation.about.AboutKey
import com.sample.tasks.feature.settings.presentation.appearance.AppearanceKey
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.settingsEntry(navigator: Navigator) {
    entry<SettingsKey> {
        val viewModel: SettingsViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = LocalSnackbarHostState.current
        val resources = LocalResources.current

        SettingsScreen(state = state, onIntent = viewModel::onIntent)

        EffectCollector(viewModel.effect) { effect ->
            when (effect) {
                SettingsEffect.NavigateToAppearance -> navigator.navigate(AppearanceKey)
                SettingsEffect.NavigateToDevTools -> navigator.navigate(DevToolsKey)
                SettingsEffect.NavigateToAbout -> navigator.navigate(AboutKey)
                is SettingsEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message.asString(resources))
            }
        }
    }
}
