package com.sample.tasks.feature.example.data

import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.domain.result.resultOf
import com.sample.tasks.feature.example.domain.ExampleRepository
import com.sample.tasks.feature.example.domain.model.ExampleItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class ExampleRepositoryImpl(private val exampleLocalDataSource: ExampleLocalDataSource) : ExampleRepository {

    override fun observeItems(): Flow<List<ExampleItem>> = exampleLocalDataSource.observeItems()

    override suspend fun addItem(): DataResult<Unit> = resultOf {
        val number = exampleLocalDataSource.observeItems().first().size + 1
        exampleLocalDataSource.saveItem(ExampleItem(id = UUID.randomUUID().toString(), number = number))
    }
}
