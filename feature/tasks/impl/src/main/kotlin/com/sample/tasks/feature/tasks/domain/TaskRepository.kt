package com.sample.tasks.feature.tasks.domain

import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.SyncState
import com.sample.tasks.feature.tasks.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeTasks(): Flow<List<Task>>

    fun observeTask(taskId: String): Flow<Task?>

    fun observeCategories(): Flow<List<Category>>

    fun observeSyncState(): Flow<SyncState>

    suspend fun getTask(taskId: String): Task?

    suspend fun saveTask(task: Task): DataResult<Unit>

    suspend fun deleteTask(taskId: String): DataResult<Unit>

    suspend fun dismissChangedElsewhere(taskId: String): DataResult<Unit>

    suspend fun sync(): DataResult<Unit>

    // Changes still waiting for their upload.
    suspend fun hasPendingChanges(): Boolean

    // Waiting or failed: everything a sign out would lose.
    suspend fun hasUnsentChanges(): Boolean

    suspend fun clearLocalData()
}
