package com.sample.tasks.feature.tasks.presentation.tasklist

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.sample.tasks.core.domain.connectivity.ConnectivityObserver
import com.sample.tasks.core.domain.dispatcher.DispatcherProvider
import com.sample.tasks.core.domain.error.NoConnectionException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.presentation.error.toUiText
import com.sample.tasks.core.presentation.mvi.MviViewModel
import com.sample.tasks.feature.tasks.domain.TaskRepository
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.domain.model.StatusFilter
import com.sample.tasks.feature.tasks.domain.model.SyncState
import com.sample.tasks.feature.tasks.domain.model.Task
import com.sample.tasks.feature.tasks.domain.model.TaskFilter
import com.sample.tasks.feature.tasks.domain.model.TaskSort
import com.sample.tasks.feature.tasks.domain.usecase.FilterTasksUseCase
import com.sample.tasks.feature.tasks.domain.usecase.SetTaskCompletedUseCase
import com.sample.tasks.feature.tasks.presentation.component.toItems
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate

@OptIn(FlowPreview::class, SavedStateHandleSaveableApi::class)
class TaskListViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository,
    connectivityObserver: ConnectivityObserver,
    private val filterTasksUseCase: FilterTasksUseCase,
    private val setTaskCompletedUseCase: SetTaskCompletedUseCase,
    private val clock: Clock,
    dispatcherProvider: DispatcherProvider,
) : MviViewModel<TaskListState, TaskListIntent, TaskListEffect>(
    // Search, filter and sort are this screen's input, so they are saved and survive process death.
    TaskListState(
        searchField = savedStateHandle.saveable(KEY_SEARCH, saver = TextFieldState.Saver) { TextFieldState() },
        filter = savedStateHandle.savedFilter(),
        sort = savedStateHandle.savedSort(),
    ),
) {

    private val searchField = localState.value.searchField

    private val searchText = snapshotFlow { searchField.text.toString() }
        .debounce { text -> if (text.isEmpty()) 0L else SEARCH_DEBOUNCE_MILLIS }
        .distinctUntilChanged()

    // combine is typed for up to five flows, so three of them are joined first.
    private val data = combine(
        taskRepository.observeTasks(),
        taskRepository.observeCategories(),
        taskRepository.observeSyncState(),
    ) { tasks, categories, syncState -> Triple(tasks, categories, syncState) }

    override val state: StateFlow<TaskListState> = combine(
        localState,
        data,
        connectivityObserver.isOnline,
        searchText,
    ) { local, (tasks, categories, syncState), isOnline, searchText ->
        local.copy(
            content = content(
                tasks = tasks,
                categories = categories,
                syncState = syncState,
                isOnline = isOnline,
                searchText = searchText,
                local = local,
            ),
            categories = categories,
            isOffline = !isOnline,
        )
    }.flowOn(dispatcherProvider.default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localState.value)

    override fun onIntent(intent: TaskListIntent) {
        when (intent) {
            is TaskListIntent.TaskClicked -> sendEffect(TaskListEffect.NavigateToTaskDetail(intent.taskId))

            is TaskListIntent.CompletedToggled -> setCompleted(taskId = intent.taskId, isCompleted = intent.isCompleted)

            TaskListIntent.AddClicked -> sendEffect(TaskListEffect.NavigateToNewTask)

            TaskListIntent.FilterClicked -> updateState { copy(showFilterSheet = true) }

            TaskListIntent.FilterSheetDismissed -> updateState { copy(showFilterSheet = false) }

            is TaskListIntent.StatusFilterSelected -> updateFilter { copy(status = intent.status) }

            is TaskListIntent.PriorityFilterToggled ->
                updateFilter { copy(priorities = priorities.toggle(intent.priority)) }

            is TaskListIntent.CategoryFilterToggled ->
                updateFilter { copy(categoryIds = categoryIds.toggle(intent.categoryId)) }

            TaskListIntent.ClearFilterClicked -> clearFilter()

            TaskListIntent.SortClicked -> updateState { copy(showSortMenu = true) }

            TaskListIntent.SortMenuDismissed -> updateState { copy(showSortMenu = false) }

            is TaskListIntent.SortSelected -> {
                savedStateHandle[KEY_SORT] = intent.sort.name
                updateState { copy(sort = intent.sort, showSortMenu = false) }
            }

            TaskListIntent.Refreshed -> refresh(showIndicator = true)

            TaskListIntent.RetryClicked -> refresh(showIndicator = false)
        }
    }

    private fun content(
        tasks: List<Task>,
        categories: List<Category>,
        syncState: SyncState,
        isOnline: Boolean,
        searchText: String,
        local: TaskListState,
    ): TaskListContent {
        if (tasks.isEmpty()) {
            // Categories come only from the server, so cached ones mean an earlier sync succeeded.
            return when (syncState) {
                SyncState.Synced -> TaskListContent.Empty

                SyncState.Running -> if (categories.isNotEmpty()) TaskListContent.Empty else TaskListContent.Loading

                is SyncState.Failed -> if (categories.isNotEmpty()) {
                    TaskListContent.Empty
                } else {
                    TaskListContent.Error(syncState.exception.toUiText())
                }

                SyncState.NotSynced -> when {
                    categories.isNotEmpty() -> TaskListContent.Empty
                    isOnline -> TaskListContent.Loading
                    else -> TaskListContent.Error(NoConnectionException().toUiText())
                }
            }
        }
        val filtered =
            filterTasksUseCase(tasks = tasks, searchText = searchText, filter = local.filter, sort = local.sort)
        return if (filtered.isEmpty()) {
            TaskListContent.NoResults
        } else {
            TaskListContent.Tasks(filtered.toItems(categories, today = LocalDate.now(clock)))
        }
    }

    private fun updateFilter(update: TaskFilter.() -> TaskFilter) {
        val filter = localState.value.filter.update()
        savedStateHandle[KEY_STATUS] = filter.status.name
        savedStateHandle[KEY_PRIORITIES] = ArrayList(filter.priorities.map { it.name })
        savedStateHandle[KEY_CATEGORY_IDS] = ArrayList(filter.categoryIds)
        updateState { copy(filter = filter) }
    }

    private fun clearFilter() {
        searchField.clearText()
        updateFilter { TaskFilter() }
        updateState { copy(showFilterSheet = false) }
    }

    private fun <T> Set<T>.toggle(value: T): Set<T> = if (value in this) this - value else this + value

    private fun setCompleted(taskId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            val result = setTaskCompletedUseCase(taskId = taskId, isCompleted = isCompleted)
            if (result is DataResult.Error) sendEffect(TaskListEffect.ShowMessage(result.exception.toUiText()))
        }
    }

    private fun refresh(showIndicator: Boolean) {
        viewModelScope.launch {
            updateState { copy(isRefreshing = showIndicator) }
            val result = taskRepository.sync()
            updateState { copy(isRefreshing = false) }
            if (result is DataResult.Error && hasCachedData()) {
                sendEffect(TaskListEffect.ShowMessage(result.exception.toUiText()))
            }
        }
    }

    // Without cached data the error is shown in place of the list, so a message would say it twice.
    private suspend fun hasCachedData(): Boolean = taskRepository.observeTasks().first().isNotEmpty() ||
        taskRepository.observeCategories().first().isNotEmpty()

    private companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 300L
        const val KEY_SEARCH = "search"
        const val KEY_STATUS = "status"
        const val KEY_PRIORITIES = "priorities"
        const val KEY_CATEGORY_IDS = "category_ids"
        const val KEY_SORT = "sort"

        fun SavedStateHandle.savedFilter(): TaskFilter = TaskFilter(
            status = get<String>(KEY_STATUS)?.let(StatusFilter::valueOf) ?: StatusFilter.ALL,
            priorities = get<ArrayList<String>>(KEY_PRIORITIES).orEmpty().map(Priority::valueOf).toSet(),
            categoryIds = get<ArrayList<String>>(KEY_CATEGORY_IDS).orEmpty().toSet(),
        )

        fun SavedStateHandle.savedSort(): TaskSort = get<String>(KEY_SORT)?.let(TaskSort::valueOf) ?: TaskSort.DUE_DATE
    }
}
