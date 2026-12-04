package com.sample.tasks.feature.tasks.presentation.categorylist

import androidx.lifecycle.viewModelScope
import com.sample.tasks.core.domain.connectivity.ConnectivityObserver
import com.sample.tasks.core.domain.dispatcher.DispatcherProvider
import com.sample.tasks.core.domain.error.NoConnectionException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.presentation.error.toUiText
import com.sample.tasks.core.presentation.mvi.MviViewModel
import com.sample.tasks.feature.tasks.domain.TaskRepository
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.SyncState
import com.sample.tasks.feature.tasks.domain.model.Task
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoryListViewModel(
    private val taskRepository: TaskRepository,
    connectivityObserver: ConnectivityObserver,
    dispatcherProvider: DispatcherProvider,
) : MviViewModel<CategoryListState, CategoryListIntent, CategoryListEffect>(CategoryListState()) {

    override val state: StateFlow<CategoryListState> = combine(
        localState,
        taskRepository.observeCategories(),
        taskRepository.observeTasks(),
        taskRepository.observeSyncState(),
        connectivityObserver.isOnline,
    ) { local, categories, tasks, syncState, isOnline ->
        local.copy(
            content = content(categories = categories, tasks = tasks, syncState = syncState, isOnline = isOnline),
        )
    }.flowOn(dispatcherProvider.default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localState.value)

    override fun onIntent(intent: CategoryListIntent) {
        when (intent) {
            is CategoryListIntent.CategoryClicked -> sendEffect(
                CategoryListEffect.NavigateToCategoryDetail(intent.categoryId),
            )

            CategoryListIntent.Refreshed -> refresh(showIndicator = true)

            CategoryListIntent.RetryClicked -> refresh(showIndicator = false)
        }
    }

    private fun content(
        categories: List<Category>,
        tasks: List<Task>,
        syncState: SyncState,
        isOnline: Boolean,
    ): CategoryListContent {
        if (categories.isEmpty()) {
            return when (syncState) {
                SyncState.Synced -> CategoryListContent.Empty

                SyncState.Running -> CategoryListContent.Loading

                is SyncState.Failed -> CategoryListContent.Error(syncState.exception.toUiText())

                SyncState.NotSynced -> if (isOnline) {
                    CategoryListContent.Loading
                } else {
                    CategoryListContent.Error(NoConnectionException().toUiText())
                }
            }
        }
        val openCounts = tasks.filterNot { it.isCompleted }.groupingBy { it.categoryId }.eachCount()
        return CategoryListContent.Categories(
            items = categories.map { CategorySummary(category = it, openCount = openCounts[it.id] ?: 0) },
        )
    }

    private fun refresh(showIndicator: Boolean) {
        viewModelScope.launch {
            updateState { copy(isRefreshing = showIndicator) }
            val result = taskRepository.sync()
            updateState { copy(isRefreshing = false) }
            if (result is DataResult.Error && hasCachedData()) {
                sendEffect(CategoryListEffect.ShowMessage(result.exception.toUiText()))
            }
        }
    }

    // Without cached data the error is shown in place of the list, so a message would say it twice.
    private suspend fun hasCachedData(): Boolean = taskRepository.observeCategories().first().isNotEmpty()
}
