package com.sample.tasks.feature.example.presentation.example

import app.cash.turbine.test
import com.sample.tasks.core.domain.error.NoConnectionException
import com.sample.tasks.core.presentation.error.toUiText
import com.sample.tasks.core.presentation.text.UiText
import com.sample.tasks.core.testing.MainDispatcherRule
import com.sample.tasks.feature.example.FakeExampleRepository
import com.sample.tasks.feature.example.R
import com.sample.tasks.feature.example.domain.model.ExampleItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val exampleRepository = FakeExampleRepository()

    private val viewModel by lazy { ExampleViewModel(exampleRepository) }

    @Test
    fun `no items shows empty content`() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.state.test {
            advanceUntilIdle()
            assertEquals(ExampleContent.Empty, expectMostRecentItem().content)
        }
    }

    @Test
    fun `stored items are shown`() = runTest(mainDispatcherRule.testDispatcher) {
        val items = listOf(ExampleItem(id = "1", number = 1))
        exampleRepository.items.value = items

        viewModel.state.test {
            advanceUntilIdle()
            assertEquals(ExampleContent.Items(items), expectMostRecentItem().content)
        }
    }

    @Test
    fun `retry after a failed load shows the items`() = runTest(mainDispatcherRule.testDispatcher) {
        val exception = NoConnectionException()
        val items = listOf(ExampleItem(id = "1", number = 1))
        exampleRepository.items.value = items
        exampleRepository.observeError = exception

        viewModel.state.test {
            advanceUntilIdle()
            assertEquals(ExampleContent.Error(exception.toUiText()), expectMostRecentItem().content)

            exampleRepository.observeError = null
            viewModel.onIntent(ExampleIntent.RetryClicked)
            advanceUntilIdle()
            assertEquals(ExampleContent.Items(items), expectMostRecentItem().content)
        }
    }

    @Test
    fun `adding an item shows a confirmation`() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.effect.test {
            viewModel.onIntent(ExampleIntent.AddClicked)

            assertEquals(ExampleEffect.ShowMessage(UiText.Resource(R.string.example_message_added)), awaitItem())
        }
        assertEquals(1, exampleRepository.items.value.size)
    }

    @Test
    fun `failed add shows the error message`() = runTest(mainDispatcherRule.testDispatcher) {
        val exception = NoConnectionException()
        exampleRepository.addError = exception

        viewModel.effect.test {
            viewModel.onIntent(ExampleIntent.AddClicked)

            assertEquals(ExampleEffect.ShowMessage(exception.toUiText()), awaitItem())
        }
    }
}
