package com.sample.tasks.feature.tasks.presentation.tasklist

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
import com.sample.tasks.feature.tasks.api.TaskListKey
import com.sample.tasks.feature.tasks.presentation.taskedit.TaskEditKey
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.taskListEntry(navigator: Navigator) {
    entry<TaskListKey> {
        val viewModel: TaskListViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = LocalSnackbarHostState.current
        val resources = LocalResources.current

        TaskListScreen(state = state, onIntent = viewModel::onIntent)

        EffectCollector(viewModel.effect) { effect ->
            when (effect) {
                is TaskListEffect.NavigateToTaskDetail -> navigator.navigate(TaskDetailKey(effect.taskId))
                TaskListEffect.NavigateToNewTask -> navigator.navigate(TaskEditKey())
                is TaskListEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message.asString(resources))
            }
        }
    }
}
