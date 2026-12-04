package com.sample.tasks.feature.tasks.presentation.taskdetail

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
import com.sample.tasks.feature.tasks.api.TaskDetailKey
import com.sample.tasks.feature.tasks.presentation.taskedit.TaskEditKey
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.taskDetailEntry(navigator: Navigator) {
    entry<TaskDetailKey> { key ->
        val viewModel: TaskDetailViewModel = koinViewModel { parametersOf(key.taskId) }
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = LocalSnackbarHostState.current
        val resources = LocalResources.current

        TaskDetailScreen(state = state, onIntent = viewModel::onIntent)

        // Deleted is State, not an Effect: it must not be lost if the screen is not visible at that moment.
        LaunchedEffect(state.isDeleted) {
            if (state.isDeleted) navigator.goBack()
        }

        EffectCollector(viewModel.effect) { effect ->
            when (effect) {
                TaskDetailEffect.NavigateUp -> navigator.goBack()
                is TaskDetailEffect.NavigateToTaskEdit -> navigator.navigate(TaskEditKey(taskId = effect.taskId))
                is TaskDetailEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message.asString(resources))
            }
        }
    }
}
