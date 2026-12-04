package com.sample.tasks.feature.tasks

import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.tasks.domain.TaskRepository
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.SyncState
import com.sample.tasks.feature.tasks.domain.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeTaskRepository : TaskRepository {

    val tasks = MutableStateFlow<List<Task>>(emptyList())
    val categories = MutableStateFlow<List<Category>>(emptyList())
    val syncState = MutableStateFlow<SyncState>(SyncState.NotSynced)
    var syncResult: DataResult<Unit> = DataResult.Success(Unit)
    var saveResult: DataResult<Unit> = DataResult.Success(Unit)
    var hasPendingChanges = false
    var syncCount = 0
        private set
    var saveCount = 0
        private set

    override fun observeTasks(): Flow<List<Task>> = tasks

    override fun observeTask(taskId: String): Flow<Task?> = tasks.map { list -> list.find { it.id == taskId } }

    override fun observeCategories(): Flow<List<Category>> = categories

    override fun observeSyncState(): Flow<SyncState> = syncState

    override suspend fun getTask(taskId: String): Task? = tasks.value.find { it.id == taskId }

    override suspend fun saveTask(task: Task): DataResult<Unit> {
        saveCount++
        if (saveResult is DataResult.Success) tasks.update { list -> list.filterNot { it.id == task.id } + task }
        return saveResult
    }

    override suspend fun deleteTask(taskId: String): DataResult<Unit> {
        tasks.update { list -> list.filterNot { it.id == taskId } }
        return DataResult.Success(Unit)
    }

    override suspend fun dismissChangedElsewhere(taskId: String): DataResult<Unit> = DataResult.Success(Unit)

    override suspend fun sync(): DataResult<Unit> {
        syncCount++
        return syncResult
    }

    override suspend fun hasPendingChanges(): Boolean = hasPendingChanges

    override suspend fun hasUnsentChanges(): Boolean = false

    override suspend fun clearLocalData() {
        tasks.value = emptyList()
        categories.value = emptyList()
    }
}
