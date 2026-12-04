package com.sample.tasks.feature.auth.presentation.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.sample.tasks.core.presentation.mvi.EffectCollector
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.text.asString
import com.sample.tasks.feature.auth.api.OnboardingKey
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.onboardingEntry() {
    entry<OnboardingKey> {
        val viewModel: OnboardingViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = LocalSnackbarHostState.current
        val resources = LocalResources.current

        OnboardingScreen(state = state, onIntent = viewModel::onIntent)

        EffectCollector(viewModel.effect) { effect ->
            when (effect) {
                is OnboardingEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message.asString(resources))
            }
        }
    }
}
