package com.sample.tasks.feature.example.data

import com.sample.tasks.feature.example.domain.model.ExampleItem
import kotlinx.coroutines.flow.Flow

interface ExampleLocalDataSource {
    fun observeItems(): Flow<List<ExampleItem>>

    suspend fun saveItem(item: ExampleItem)
}
