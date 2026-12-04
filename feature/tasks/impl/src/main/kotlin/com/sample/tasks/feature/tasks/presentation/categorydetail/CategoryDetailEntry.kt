package com.sample.tasks.feature.tasks.presentation.categorydetail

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

fun EntryProviderScope<NavKey>.categoryDetailEntry(navigator: Navigator) {
    entry<CategoryDetailKey> { key ->
        val viewModel: CategoryDetailViewModel = koinViewModel { parametersOf(key.categoryId) }
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = LocalSnackbarHostState.current
        val resources = LocalResources.current

        CategoryDetailScreen(state = state, onIntent = viewModel::onIntent)

        EffectCollector(viewModel.effect) { effect ->
            when (effect) {
                is CategoryDetailEffect.NavigateToTaskDetail -> navigator.navigate(TaskDetailKey(effect.taskId))

                is CategoryDetailEffect.NavigateToNewTask -> navigator.navigate(
                    TaskEditKey(categoryId = effect.categoryId),
                )

                CategoryDetailEffect.NavigateUp -> navigator.goBack()

                is CategoryDetailEffect.ShowMessage -> snackbarHostState.showSnackbar(
                    effect.message.asString(resources),
                )
            }
        }
    }
}
