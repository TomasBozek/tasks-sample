package com.sample.tasks.feature.example

import com.sample.tasks.core.domain.error.DomainException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.example.domain.ExampleRepository
import com.sample.tasks.feature.example.domain.model.ExampleItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

class FakeExampleRepository : ExampleRepository {

    val items = MutableStateFlow<List<ExampleItem>>(emptyList())
    var addError: DomainException? = null
    var observeError: DomainException? = null

    override fun observeItems(): Flow<List<ExampleItem>> = flow {
        observeError?.let { throw it }
        emitAll(items)
    }

    override suspend fun addItem(): DataResult<Unit> {
        addError?.let { return DataResult.Error(it) }
        items.update { it + ExampleItem(id = "${it.size + 1}", number = it.size + 1) }
        return DataResult.Success(Unit)
    }
}
