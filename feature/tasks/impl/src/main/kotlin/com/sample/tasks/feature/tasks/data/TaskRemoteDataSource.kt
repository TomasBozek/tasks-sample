package com.sample.tasks.feature.tasks.data

import com.sample.tasks.feature.tasks.data.model.DeleteResult
import com.sample.tasks.feature.tasks.data.model.RemoteTask
import com.sample.tasks.feature.tasks.data.model.UpsertResult
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.Task

interface TaskRemoteDataSource {
    suspend fun fetchTasks(): List<RemoteTask>

    suspend fun fetchCategories(): List<Category>

    suspend fun upsertTask(task: Task, baseVersion: Int?): UpsertResult

    suspend fun deleteTask(taskId: String, baseVersion: Int?): DeleteResult
}
