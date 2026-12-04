package com.sample.tasks.feature.settings.presentation.about

import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.sample.tasks.core.presentation.mvi.EffectCollector
import com.sample.tasks.core.presentation.navigation.Navigator
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.feature.settings.R
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.aboutEntry(navigator: Navigator) {
    entry<AboutKey> {
        val viewModel: AboutViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val uriHandler = LocalUriHandler.current
        val snackbarHostState = LocalSnackbarHostState.current
        val resources = LocalResources.current

        AboutScreen(state = state, onIntent = viewModel::onIntent)

        EffectCollector(viewModel.effect) { effect ->
            when (effect) {
                // openUri throws when no app can open the link.
                is AboutEffect.OpenUrl -> try {
                    uriHandler.openUri(effect.url)
                } catch (exception: IllegalArgumentException) {
                    snackbarHostState.showSnackbar(resources.getString(R.string.settings_message_cannot_open_link))
                }

                AboutEffect.NavigateUp -> navigator.goBack()
            }
        }
    }
}
