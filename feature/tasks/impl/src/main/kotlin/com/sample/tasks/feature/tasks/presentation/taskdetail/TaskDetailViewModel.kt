package com.sample.tasks.feature.tasks.presentation.taskdetail

import androidx.lifecycle.viewModelScope
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.presentation.error.toUiText
import com.sample.tasks.core.presentation.mvi.MviViewModel
import com.sample.tasks.feature.tasks.domain.TaskRepository
import com.sample.tasks.feature.tasks.domain.usecase.SetTaskCompletedUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskDetailViewModel(
    private val taskId: String,
    private val taskRepository: TaskRepository,
    private val setTaskCompletedUseCase: SetTaskCompletedUseCase,
) : MviViewModel<TaskDetailState, TaskDetailIntent, TaskDetailEffect>(TaskDetailState()) {

    override val state: StateFlow<TaskDetailState> = combine(
        localState,
        taskRepository.observeTask(taskId),
        taskRepository.observeCategories(),
    ) { local, task, categories ->
        val content = when {
            task != null -> TaskDetailContent.Loaded(
                task = task,
                category = categories.find { it.id == task.categoryId },
            )

            local.isDeleting -> TaskDetailContent.Loading

            else -> TaskDetailContent.NotFound
        }
        local.copy(content = content)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localState.value)

    override fun onIntent(intent: TaskDetailIntent) {
        when (intent) {
            TaskDetailIntent.BackClicked -> sendEffect(TaskDetailEffect.NavigateUp)
            TaskDetailIntent.EditClicked -> sendEffect(TaskDetailEffect.NavigateToTaskEdit(taskId))
            is TaskDetailIntent.CompletedToggled -> setCompleted(intent.isCompleted)
            TaskDetailIntent.MenuClicked -> updateState { copy(showMenu = true) }
            TaskDetailIntent.MenuDismissed -> updateState { copy(showMenu = false) }
            TaskDetailIntent.DeleteClicked -> updateState { copy(showMenu = false, showDeleteDialog = true) }
            TaskDetailIntent.DeleteDismissed -> updateState { copy(showDeleteDialog = false) }
            TaskDetailIntent.DeleteConfirmed -> delete()
            TaskDetailIntent.ChangedElsewhereDismissed -> dismissChangedElsewhere()
        }
    }

    private fun setCompleted(isCompleted: Boolean) {
        viewModelScope.launch {
            val result = setTaskCompletedUseCase(taskId = taskId, isCompleted = isCompleted)
            if (result is DataResult.Error) sendEffect(TaskDetailEffect.ShowMessage(result.exception.toUiText()))
        }
    }

    private fun dismissChangedElsewhere() {
        viewModelScope.launch {
            val result = taskRepository.dismissChangedElsewhere(taskId)
            if (result is DataResult.Error) sendEffect(TaskDetailEffect.ShowMessage(result.exception.toUiText()))
        }
    }

    private fun delete() {
        updateState { copy(showDeleteDialog = false, isDeleting = true) }
        viewModelScope.launch {
            when (val result = taskRepository.deleteTask(taskId)) {
                is DataResult.Success -> updateState { copy(isDeleted = true) }

                is DataResult.Error -> {
                    updateState { copy(isDeleting = false) }
                    sendEffect(TaskDetailEffect.ShowMessage(result.exception.toUiText()))
                }
            }
        }
    }
}
