package com.sample.tasks.feature.example.presentation.example

import androidx.lifecycle.viewModelScope
import com.sample.tasks.core.domain.error.DomainException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.presentation.error.toUiText
import com.sample.tasks.core.presentation.mvi.MviViewModel
import com.sample.tasks.core.presentation.text.UiText
import com.sample.tasks.feature.example.R
import com.sample.tasks.feature.example.domain.ExampleRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleViewModel(private val exampleRepository: ExampleRepository) :
    MviViewModel<ExampleState, ExampleIntent, ExampleEffect>(ExampleState()) {

    // A flow that has failed is over, so every retry observes the items again.
    private val retryCount = MutableStateFlow(0)

    override val state: StateFlow<ExampleState> = combine(
        localState,
        retryCount.flatMapLatest { observeContent() },
    ) { local, content ->
        local.copy(content = content)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localState.value)

    override fun onIntent(intent: ExampleIntent) {
        when (intent) {
            ExampleIntent.AddClicked -> addItem()
            is ExampleIntent.ItemClicked -> showItem(intent.itemId)
            ExampleIntent.RetryClicked -> retryCount.update { it + 1 }
        }
    }

    private fun addItem() {
        viewModelScope.launch {
            val message = when (val result = exampleRepository.addItem()) {
                is DataResult.Success -> UiText.Resource(R.string.example_message_added)
                is DataResult.Error -> result.exception.toUiText()
            }
            sendEffect(ExampleEffect.ShowMessage(message))
        }
    }

    private fun showItem(itemId: String) {
        val items = (state.value.content as? ExampleContent.Items)?.items.orEmpty()
        val item = items.find { it.id == itemId } ?: return
        sendEffect(ExampleEffect.ShowMessage(UiText.Resource(R.string.example_label_item, listOf(item.number))))
    }

    private fun observeContent(): Flow<ExampleContent> = exampleRepository.observeItems()
        .map { items -> if (items.isEmpty()) ExampleContent.Empty else ExampleContent.Items(items) }
        .catch { exception ->
            // Only an expected error becomes an error state. Anything else is a bug and has to crash.
            if (exception !is DomainException) throw exception
            emit(ExampleContent.Error(exception.toUiText()))
        }
}
