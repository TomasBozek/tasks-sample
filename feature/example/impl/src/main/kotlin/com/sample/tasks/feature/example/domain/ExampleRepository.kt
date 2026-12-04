package com.sample.tasks.feature.example.domain

import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.example.domain.model.ExampleItem
import kotlinx.coroutines.flow.Flow

interface ExampleRepository {
    fun observeItems(): Flow<List<ExampleItem>>

    suspend fun addItem(): DataResult<Unit>
}
