package com.sample.tasks.feature.example.data

import com.sample.tasks.feature.example.domain.ExampleItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class InMemoryExampleLocalDataSource : ExampleLocalDataSource {

    private val items = MutableStateFlow<List<ExampleItem>>(emptyList())

    override fun observeItems(): Flow<List<ExampleItem>> = items

    override suspend fun saveItem(item: ExampleItem) {
        items.update { it + item }
    }
}
