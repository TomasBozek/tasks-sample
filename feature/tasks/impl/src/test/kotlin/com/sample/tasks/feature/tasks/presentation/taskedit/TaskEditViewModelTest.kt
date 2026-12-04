package com.sample.tasks.feature.tasks.presentation.taskedit

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.presentation.error.toUiText
import com.sample.tasks.core.presentation.text.UiText
import com.sample.tasks.core.testing.FakeAnalytics
import com.sample.tasks.core.testing.MainDispatcherRule
import com.sample.tasks.feature.settings.api.RemoteConfig
import com.sample.tasks.feature.settings.api.RemoteConfigRepository
import com.sample.tasks.feature.tasks.FakeTaskRepository
import com.sample.tasks.feature.tasks.R
import com.sample.tasks.feature.tasks.domain.usecase.SaveTaskUseCase
import com.sample.tasks.feature.tasks.domain.usecase.ValidateTaskTitleUseCase
import com.sample.tasks.feature.tasks.testClock
import com.sample.tasks.feature.tasks.testTask
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskEditViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val taskRepository = FakeTaskRepository()

    @Test
    fun `tapping save twice saves once`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = createViewModel()
        viewModel.state.test {
            advanceUntilIdle()
            expectMostRecentItem().titleField.setTextAndPlaceCursorAtEnd("Buy milk")

            viewModel.onIntent(TaskEditIntent.SaveClicked)
            viewModel.onIntent(TaskEditIntent.SaveClicked)
            advanceUntilIdle()

            assertEquals(1, taskRepository.saveCount)
            assertEquals(listOf("Buy milk"), taskRepository.tasks.value.map { it.title })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a blank title is rejected and nothing is saved`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = createViewModel()
        viewModel.state.test {
            advanceUntilIdle()
            expectMostRecentItem().titleField.setTextAndPlaceCursorAtEnd("   ")

            viewModel.onIntent(TaskEditIntent.SaveClicked)
            advanceUntilIdle()

            assertEquals(UiText.Resource(R.string.tasks_error_title_empty), expectMostRecentItem().titleError)
            assertTrue(taskRepository.tasks.value.isEmpty())
        }
    }

    @Test
    fun `the title error goes away once the title is fixed`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = createViewModel()
        viewModel.state.test {
            advanceUntilIdle()
            viewModel.onIntent(TaskEditIntent.SaveClicked)
            advanceUntilIdle()
            val rejected = expectMostRecentItem()

            rejected.titleField.setTextAndPlaceCursorAtEnd("Buy milk")
            Snapshot.sendApplyNotifications()
            advanceUntilIdle()

            assertEquals(UiText.Resource(R.string.tasks_error_title_empty), rejected.titleError)
            assertNull(expectMostRecentItem().titleError)
        }
    }

    @Test
    fun `a failed save shows a message and stays on the form`() = runTest(mainDispatcherRule.testDispatcher) {
        taskRepository.saveResult = DataResult.Error(InternalErrorException())
        val viewModel = createViewModel()
        viewModel.state.test {
            advanceUntilIdle()
            expectMostRecentItem().titleField.setTextAndPlaceCursorAtEnd("Buy milk")

            viewModel.onIntent(TaskEditIntent.SaveClicked)
            advanceUntilIdle()

            val state = expectMostRecentItem()
            assertFalse(state.isSaved)
            assertFalse(state.isSaving)
        }
        viewModel.effect.test {
            assertEquals(TaskEditEffect.ShowMessage(InternalErrorException().toUiText()), awaitItem())
        }
    }

    @Test
    fun `saving keeps fields the form does not edit`() = runTest(mainDispatcherRule.testDispatcher) {
        taskRepository.tasks.value = listOf(testTask(id = "1", title = "Old", isCompleted = true))
        val viewModel = createViewModel(taskId = "1")
        viewModel.state.test {
            advanceUntilIdle()
            expectMostRecentItem().titleField.setTextAndPlaceCursorAtEnd("New")

            viewModel.onIntent(TaskEditIntent.SaveClicked)
            advanceUntilIdle()

            val saved = taskRepository.tasks.value.single()
            assertEquals("New", saved.title)
            assertTrue(saved.isCompleted)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a task replaced by a sync while the form is open is shown again and not saved`() =
        runTest(mainDispatcherRule.testDispatcher) {
            taskRepository.tasks.value = listOf(testTask(id = "1", title = "Old"))
            val viewModel = createViewModel(taskId = "1")
            viewModel.state.test {
                advanceUntilIdle()
                expectMostRecentItem().titleField.setTextAndPlaceCursorAtEnd("Mine")
                taskRepository.tasks.value = listOf(testTask(id = "1", title = "Theirs"))

                viewModel.onIntent(TaskEditIntent.SaveClicked)
                advanceUntilIdle()

                val state = expectMostRecentItem()
                assertEquals("Theirs", state.titleField.text.toString())
                assertFalse(state.isSaved)
                assertEquals(0, taskRepository.saveCount)
            }
            viewModel.effect.test {
                assertEquals(
                    TaskEditEffect.ShowMessage(UiText.Resource(R.string.tasks_message_changed_elsewhere)),
                    awaitItem(),
                )
            }
        }

    @Test
    fun `back with unsaved changes asks before leaving`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = createViewModel()
        viewModel.state.test {
            advanceUntilIdle()
            expectMostRecentItem().titleField.setTextAndPlaceCursorAtEnd("Draft")

            viewModel.onIntent(TaskEditIntent.BackClicked)
            advanceUntilIdle()

            assertTrue(expectMostRecentItem().showDiscardDialog)
        }
    }

    @Test
    fun `back without changes leaves at once`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = createViewModel()
        viewModel.effect.test {
            advanceUntilIdle()

            viewModel.onIntent(TaskEditIntent.BackClicked)

            assertEquals(TaskEditEffect.NavigateUp, awaitItem())
        }
    }

    private fun createViewModel(taskId: String? = null) = TaskEditViewModel(
        taskId = taskId,
        categoryId = null,
        savedStateHandle = SavedStateHandle(),
        taskRepository = taskRepository,
        remoteConfigRepository = FakeRemoteConfigRepository(),
        saveTaskUseCase = SaveTaskUseCase(taskRepository, FakeAnalytics()),
        validateTaskTitleUseCase = ValidateTaskTitleUseCase(),
        clock = testClock,
    )

    private class FakeRemoteConfigRepository : RemoteConfigRepository {
        override fun observeConfig(): Flow<RemoteConfig> = flowOf(RemoteConfig.DEFAULT)
    }
}
