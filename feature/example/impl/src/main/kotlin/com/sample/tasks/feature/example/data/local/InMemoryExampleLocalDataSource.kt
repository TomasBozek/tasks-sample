package com.sample.tasks.feature.example.data.local

import com.sample.tasks.feature.example.data.ExampleLocalDataSource
import com.sample.tasks.feature.example.domain.model.ExampleItem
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
