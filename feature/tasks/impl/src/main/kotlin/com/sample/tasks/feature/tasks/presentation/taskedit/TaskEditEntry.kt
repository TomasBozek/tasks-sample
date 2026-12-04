package com.sample.tasks.feature.tasks.presentation.taskedit

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.sample.tasks.core.presentation.mvi.EffectCollector
import com.sample.tasks.core.presentation.navigation.Navigator
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.text.asString
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.taskEditEntry(navigator: Navigator) {
    entry<TaskEditKey> { key ->
        val viewModel: TaskEditViewModel = koinViewModel { parametersOf(key.taskId, key.categoryId) }
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = LocalSnackbarHostState.current
        val resources = LocalResources.current

        TaskEditScreen(state = state, onIntent = viewModel::onIntent)

        // Saved is State, not an Effect: it must not be lost if the screen is not visible at that moment.
        LaunchedEffect(state.isSaved) {
            if (state.isSaved) navigator.goBack()
        }

        EffectCollector(viewModel.effect) { effect ->
            when (effect) {
                TaskEditEffect.NavigateUp -> navigator.goBack()
                is TaskEditEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message.asString(resources))
            }
        }
    }
}
