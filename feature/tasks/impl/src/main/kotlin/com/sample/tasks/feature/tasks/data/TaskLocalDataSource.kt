package com.sample.tasks.feature.tasks.data

import com.sample.tasks.feature.tasks.data.model.PendingChange
import com.sample.tasks.feature.tasks.data.model.RemoteTask
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskLocalDataSource {
    fun observeTasks(): Flow<List<Task>>

    fun observeTask(taskId: String): Flow<Task?>

    fun observeCategories(): Flow<List<Category>>

    suspend fun getTask(taskId: String): Task?

    suspend fun getPendingChanges(): List<PendingChange>

    suspend fun saveLocalChange(task: Task)

    suspend fun markLocallyDeleted(taskId: String)

    suspend fun markUploaded(taskId: String, serverVersion: Int, localRevision: Int)

    suspend fun markFailed(taskId: String, localRevision: Int)

    suspend fun hasUnsentChanges(): Boolean

    suspend fun deleteTask(taskId: String)

    suspend fun replaceWithServerTask(serverTask: RemoteTask, localRevision: Int)

    suspend fun dismissChangedElsewhere(taskId: String)

    suspend fun clearAll()

    suspend fun applyServerData(tasks: List<RemoteTask>, categories: List<Category>)
}
