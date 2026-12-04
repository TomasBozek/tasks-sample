package com.sample.tasks.feature.tasks.presentation.categorydetail

import androidx.lifecycle.viewModelScope
import com.sample.tasks.core.domain.dispatcher.DispatcherProvider
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.presentation.error.toUiText
import com.sample.tasks.core.presentation.mvi.MviViewModel
import com.sample.tasks.feature.tasks.domain.TaskRepository
import com.sample.tasks.feature.tasks.domain.model.TaskFilter
import com.sample.tasks.feature.tasks.domain.model.TaskSort
import com.sample.tasks.feature.tasks.domain.usecase.FilterTasksUseCase
import com.sample.tasks.feature.tasks.domain.usecase.SetTaskCompletedUseCase
import com.sample.tasks.feature.tasks.presentation.component.toItems
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate

class CategoryDetailViewModel(
    private val categoryId: String,
    private val taskRepository: TaskRepository,
    private val filterTasksUseCase: FilterTasksUseCase,
    private val setTaskCompletedUseCase: SetTaskCompletedUseCase,
    private val clock: Clock,
    dispatcherProvider: DispatcherProvider,
) : MviViewModel<CategoryDetailState, CategoryDetailIntent, CategoryDetailEffect>(CategoryDetailState()) {

    override val state: StateFlow<CategoryDetailState> = combine(
        localState,
        taskRepository.observeCategories(),
        taskRepository.observeTasks(),
    ) { local, categories, tasks ->
        val category = categories.find { it.id == categoryId }
        val content = if (category == null) {
            CategoryDetailContent.NotFound
        } else {
            val categoryTasks = filterTasksUseCase(
                tasks = tasks,
                searchText = "",
                filter = TaskFilter(categoryIds = setOf(categoryId)),
                sort = TaskSort.DUE_DATE,
            )
            CategoryDetailContent.Loaded(
                category = category,
                openCount = categoryTasks.count { !it.isCompleted },
                completedCount = categoryTasks.count { it.isCompleted },
                items = categoryTasks.toItems(categories, today = LocalDate.now(clock)),
            )
        }
        local.copy(content = content)
    }.flowOn(dispatcherProvider.default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localState.value)

    override fun onIntent(intent: CategoryDetailIntent) {
        when (intent) {
            is CategoryDetailIntent.TaskClicked -> sendEffect(CategoryDetailEffect.NavigateToTaskDetail(intent.taskId))

            is CategoryDetailIntent.CompletedToggled -> setCompleted(
                taskId = intent.taskId,
                isCompleted = intent.isCompleted,
            )

            CategoryDetailIntent.AddClicked -> sendEffect(CategoryDetailEffect.NavigateToNewTask(categoryId))

            CategoryDetailIntent.BackClicked -> sendEffect(CategoryDetailEffect.NavigateUp)

            CategoryDetailIntent.Refreshed -> refresh()
        }
    }

    private fun setCompleted(taskId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            val result = setTaskCompletedUseCase(taskId = taskId, isCompleted = isCompleted)
            if (result is DataResult.Error) sendEffect(CategoryDetailEffect.ShowMessage(result.exception.toUiText()))
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            updateState { copy(isRefreshing = true) }
            val result = taskRepository.sync()
            updateState { copy(isRefreshing = false) }
            if (result is DataResult.Error) sendEffect(CategoryDetailEffect.ShowMessage(result.exception.toUiText()))
        }
    }
}
