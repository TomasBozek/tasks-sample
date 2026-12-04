package com.sample.tasks.feature.tasks.presentation.tasklist

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.sample.tasks.core.domain.connectivity.ConnectivityObserver
import com.sample.tasks.core.domain.error.NoConnectionException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.presentation.error.toUiText
import com.sample.tasks.core.testing.FakeAnalytics
import com.sample.tasks.core.testing.FakeDispatcherProvider
import com.sample.tasks.core.testing.MainDispatcherRule
import com.sample.tasks.feature.tasks.FakeTaskRepository
import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.domain.model.StatusFilter
import com.sample.tasks.feature.tasks.domain.model.SyncState
import com.sample.tasks.feature.tasks.domain.model.TaskFilter
import com.sample.tasks.feature.tasks.domain.model.TaskSort
import com.sample.tasks.feature.tasks.domain.usecase.FilterTasksUseCase
import com.sample.tasks.feature.tasks.domain.usecase.SetTaskCompletedUseCase
import com.sample.tasks.feature.tasks.testCategory
import com.sample.tasks.feature.tasks.testClock
import com.sample.tasks.feature.tasks.testTask
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class TaskListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val taskRepository = FakeTaskRepository()
    private val connectivityObserver = FakeConnectivityObserver()

    private val savedStateHandle = SavedStateHandle()

    private val viewModel by lazy { createViewModel() }

    @Test
    fun `no tasks after a sync is empty, not no results`() = runTest(mainDispatcherRule.testDispatcher) {
        taskRepository.categories.value = listOf(testCategory())
        taskRepository.syncState.value = SyncState.Synced

        viewModel.state.test {
            advanceUntilIdle()
            assertEquals(TaskListContent.Empty, expectMostRecentItem().content)
        }
    }

    @Test
    fun `a failed sync with cached data keeps the empty list`() = runTest(mainDispatcherRule.testDispatcher) {
        taskRepository.categories.value = listOf(testCategory())
        taskRepository.syncState.value = SyncState.Failed(NoConnectionException())

        viewModel.state.test {
            advanceUntilIdle()
            assertEquals(TaskListContent.Empty, expectMostRecentItem().content)
        }
    }

    @Test
    fun `a sync with cached data keeps the empty list`() = runTest(mainDispatcherRule.testDispatcher) {
        taskRepository.categories.value = listOf(testCategory())
        taskRepository.syncState.value = SyncState.Running

        viewModel.state.test {
            advanceUntilIdle()
            assertEquals(TaskListContent.Empty, expectMostRecentItem().content)
        }
    }

    @Test
    fun `before the first sync the list is loading`() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.state.test {
            advanceUntilIdle()
            assertEquals(TaskListContent.Loading, expectMostRecentItem().content)
        }
    }

    @Test
    fun `offline before the first sync is a connection error`() = runTest(mainDispatcherRule.testDispatcher) {
        connectivityObserver.isOnline.value = false

        viewModel.state.test {
            advanceUntilIdle()
            assertEquals(TaskListContent.Error(NoConnectionException().toUiText()), expectMostRecentItem().content)
        }
    }

    @Test
    fun `search that matches nothing is no results`() = runTest(mainDispatcherRule.testDispatcher) {
        taskRepository.tasks.value = listOf(testTask(id = "1", title = "Buy milk"))

        viewModel.state.test {
            advanceUntilIdle()
            type("report")
            advanceTimeBy(301)

            assertEquals(TaskListContent.NoResults, expectMostRecentItem().content)
        }
    }

    @Test
    fun `search is applied only after the typing pauses`() = runTest(mainDispatcherRule.testDispatcher) {
        taskRepository.tasks.value =
            listOf(testTask(id = "1", title = "Buy milk"), testTask(id = "2", title = "Write report"))

        viewModel.state.test {
            advanceUntilIdle()
            type("report")
            advanceTimeBy(200)
            assertEquals(2, (expectMostRecentItem().content as TaskListContent.Tasks).items.size)

            advanceTimeBy(101)
            val items = (expectMostRecentItem().content as TaskListContent.Tasks).items
            assertEquals(listOf("2"), items.map { it.task.id })
        }
    }

    @Test
    fun `filter and sort are restored from saved state`() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.onIntent(TaskListIntent.StatusFilterSelected(StatusFilter.OPEN))
        viewModel.onIntent(TaskListIntent.PriorityFilterToggled(Priority.HIGH))
        viewModel.onIntent(TaskListIntent.CategoryFilterToggled("work"))
        viewModel.onIntent(TaskListIntent.CategoryFilterToggled("home"))
        viewModel.onIntent(TaskListIntent.CategoryFilterToggled("home"))
        viewModel.onIntent(TaskListIntent.SortSelected(TaskSort.TITLE))

        val restored = createViewModel().state.value

        assertEquals(
            TaskFilter(status = StatusFilter.OPEN, priorities = setOf(Priority.HIGH), categoryIds = setOf("work")),
            restored.filter,
        )
        assertEquals(TaskSort.TITLE, restored.sort)
    }

    @Test
    fun `an open task due before today is overdue`() = runTest(mainDispatcherRule.testDispatcher) {
        val today = LocalDate.of(2026, 11, 29)
        taskRepository.tasks.value = listOf(
            testTask(id = "1", dueDate = today.minusDays(1)),
            testTask(id = "2", dueDate = today),
            testTask(id = "3", dueDate = today.minusDays(1), isCompleted = true),
        )

        viewModel.state.test {
            advanceUntilIdle()
            val items = (expectMostRecentItem().content as TaskListContent.Tasks).items
            assertEquals(setOf("1"), items.filter { it.isOverdue }.map { it.task.id }.toSet())
        }
    }

    @Test
    fun `clicking a task navigates to its detail`() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.effect.test {
            viewModel.onIntent(TaskListIntent.TaskClicked("1"))

            assertEquals(TaskListEffect.NavigateToTaskDetail("1"), awaitItem())
        }
    }

    @Test
    fun `a failed refresh over shown tasks says why`() = runTest(mainDispatcherRule.testDispatcher) {
        taskRepository.tasks.value = listOf(testTask(id = "1"))
        taskRepository.syncResult = DataResult.Error(NoConnectionException())

        viewModel.onIntent(TaskListIntent.Refreshed)
        advanceUntilIdle()

        viewModel.effect.test {
            assertEquals(TaskListEffect.ShowMessage(NoConnectionException().toUiText()), awaitItem())
        }
    }

    @Test
    fun `offline is shown without a connection`() = runTest(mainDispatcherRule.testDispatcher) {
        connectivityObserver.isOnline.value = false

        viewModel.state.test {
            advanceUntilIdle()
            assertTrue(expectMostRecentItem().isOffline)
        }
    }

    private fun createViewModel() = TaskListViewModel(
        savedStateHandle = savedStateHandle,
        taskRepository = taskRepository,
        connectivityObserver = connectivityObserver,
        filterTasksUseCase = FilterTasksUseCase(),
        setTaskCompletedUseCase = SetTaskCompletedUseCase(taskRepository, FakeAnalytics()),
        clock = testClock,
        dispatcherProvider = FakeDispatcherProvider(mainDispatcherRule.testDispatcher),
    )

    private fun type(text: String) {
        viewModel.state.value.searchField.setTextAndPlaceCursorAtEnd(text)
        Snapshot.sendApplyNotifications()
    }

    private class FakeConnectivityObserver : ConnectivityObserver {
        override val isOnline = MutableStateFlow(true)
    }
}
