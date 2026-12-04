package com.sample.tasks.feature.tasks.data

import com.sample.tasks.core.domain.error.BadRequestException
import com.sample.tasks.core.domain.error.DomainException
import com.sample.tasks.feature.tasks.data.model.DeleteResult
import com.sample.tasks.feature.tasks.data.model.RemoteTask
import com.sample.tasks.feature.tasks.data.model.UpsertResult
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.Task

class FakeTaskRemoteDataSource : TaskRemoteDataSource {

    val serverTasks = mutableMapOf<String, RemoteTask>()
    val categories = mutableListOf<Category>()
    var failure: Exception? = null
    var rejectedTaskIds = emptySet<String>()
    var rejection: DomainException = BadRequestException()
    var onUpsert: suspend (Task) -> Unit = {}

    override suspend fun fetchTasks(): List<RemoteTask> {
        failure?.let { throw it }
        return serverTasks.values.toList()
    }

    override suspend fun fetchCategories(): List<Category> {
        failure?.let { throw it }
        return categories.toList()
    }

    override suspend fun upsertTask(task: Task, baseVersion: Int?): UpsertResult {
        failure?.let { throw it }
        if (task.id in rejectedTaskIds) throw rejection
        onUpsert(task)

        val existing = serverTasks[task.id]
        if (existing != null && existing.version != baseVersion) return UpsertResult.Conflict(existing)

        val stored = RemoteTask(task, version = (existing?.version ?: 0) + 1)
        serverTasks[task.id] = stored
        return UpsertResult.Stored(stored)
    }

    override suspend fun deleteTask(taskId: String, baseVersion: Int?): DeleteResult {
        failure?.let { throw it }
        if (taskId in rejectedTaskIds) throw rejection

        val existing = serverTasks[taskId]
        if (existing != null && existing.version != baseVersion) return DeleteResult.Conflict(existing)

        serverTasks.remove(taskId)
        return DeleteResult.Deleted
    }
}
