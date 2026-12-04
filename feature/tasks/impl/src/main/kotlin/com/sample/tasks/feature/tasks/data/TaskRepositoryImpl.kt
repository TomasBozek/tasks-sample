package com.sample.tasks.feature.tasks.data

import com.sample.tasks.core.domain.error.BadRequestException
import com.sample.tasks.core.domain.error.ConflictException
import com.sample.tasks.core.domain.error.DomainException
import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.core.domain.error.NoConnectionException
import com.sample.tasks.core.domain.error.NotFoundException
import com.sample.tasks.core.domain.error.ServerErrorException
import com.sample.tasks.core.domain.error.UnauthorizedException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.domain.result.resultOf
import com.sample.tasks.feature.tasks.data.model.DeleteResult
import com.sample.tasks.feature.tasks.data.model.PendingChange
import com.sample.tasks.feature.tasks.data.model.UpsertResult
import com.sample.tasks.feature.tasks.domain.TaskRepository
import com.sample.tasks.feature.tasks.domain.TaskSyncScheduler
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.SyncState
import com.sample.tasks.feature.tasks.domain.model.Task
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Clock

class TaskRepositoryImpl(
    private val taskRemoteDataSource: TaskRemoteDataSource,
    private val taskLocalDataSource: TaskLocalDataSource,
    private val taskSyncScheduler: TaskSyncScheduler,
    private val clock: Clock,
) : TaskRepository {

    private val syncMutex = Mutex()
    private val syncState = MutableStateFlow<SyncState>(SyncState.NotSynced)

    override fun observeTasks(): Flow<List<Task>> = taskLocalDataSource.observeTasks()

    override fun observeTask(taskId: String): Flow<Task?> = taskLocalDataSource.observeTask(taskId)

    override fun observeCategories(): Flow<List<Category>> = taskLocalDataSource.observeCategories()

    override fun observeSyncState(): Flow<SyncState> = syncState

    override suspend fun getTask(taskId: String): Task? = taskLocalDataSource.getTask(taskId)

    override suspend fun saveTask(task: Task): DataResult<Unit> = resultOf {
        taskLocalDataSource.saveLocalChange(task.copy(updatedAt = clock.instant()))
        taskSyncScheduler.scheduleSync()
    }

    override suspend fun deleteTask(taskId: String): DataResult<Unit> = resultOf {
        taskLocalDataSource.markLocallyDeleted(taskId)
        taskSyncScheduler.scheduleSync()
    }

    override suspend fun dismissChangedElsewhere(taskId: String): DataResult<Unit> = resultOf {
        taskLocalDataSource.dismissChangedElsewhere(taskId)
    }

    override suspend fun sync(): DataResult<Unit> = syncMutex.withLock {
        val previousState = syncState.value
        syncState.value = SyncState.Running
        var result: DataResult<Unit>? = null
        try {
            result = resultOf {
                // A change saved during a sync is picked up by the next round, not by a second sync.
                // A round that changed nothing ends the loop, so it cannot repeat forever.
                do {
                    val before = taskLocalDataSource.getPendingChanges()
                    before.forEach { upload(it) }
                    fetchServerData()
                    val after = taskLocalDataSource.getPendingChanges()
                } while (after.isNotEmpty() && after != before)
            }
            result
        } finally {
            syncState.value = when (result) {
                is DataResult.Error -> SyncState.Failed(result.exception)

                is DataResult.Success -> SyncState.Synced

                // Cancelled, for example by leaving the screen that started it.
                null -> previousState
            }
        }
    }

    override suspend fun hasPendingChanges(): Boolean = taskLocalDataSource.getPendingChanges().isNotEmpty()

    override suspend fun hasUnsentChanges(): Boolean = taskLocalDataSource.hasUnsentChanges()

    // Waits for a running sync, so it cannot write the previous account's data after the clear.
    override suspend fun clearLocalData() {
        syncMutex.withLock {
            taskLocalDataSource.clearAll()
            syncState.value = SyncState.NotSynced
        }
    }

    // A change that fails for its own reason is marked failed, so it does not block the changes after it.
    // No connection, a server error and an expired session concern every change, so they end the sync.
    private suspend fun upload(change: PendingChange) {
        try {
            when (change) {
                is PendingChange.Upsert -> uploadUpsert(change)
                is PendingChange.Delete -> uploadDelete(change)
            }
        } catch (exception: DomainException) {
            when (exception) {
                is NoConnectionException, is ServerErrorException, is UnauthorizedException -> throw exception

                is BadRequestException,
                is NotFoundException,
                is ConflictException,
                is InternalErrorException,
                -> taskLocalDataSource.markFailed(change.taskId, change.localRevision)
            }
        }
    }

    private suspend fun uploadUpsert(change: PendingChange.Upsert) {
        when (val result = taskRemoteDataSource.upsertTask(change.task, change.serverVersion)) {
            is UpsertResult.Stored -> taskLocalDataSource.markUploaded(
                taskId = change.taskId,
                serverVersion = result.serverTask.version,
                localRevision = change.localRevision,
            )

            is UpsertResult.Conflict ->
                taskLocalDataSource.replaceWithServerTask(result.serverTask, change.localRevision)
        }
    }

    private suspend fun uploadDelete(change: PendingChange.Delete) {
        when (val result = taskRemoteDataSource.deleteTask(change.taskId, change.serverVersion)) {
            DeleteResult.Deleted -> taskLocalDataSource.deleteTask(change.taskId)

            is DeleteResult.Conflict ->
                taskLocalDataSource.replaceWithServerTask(result.serverTask, change.localRevision)
        }
    }

    private suspend fun fetchServerData() = coroutineScope {
        val tasks = async { taskRemoteDataSource.fetchTasks() }
        val categories = async { taskRemoteDataSource.fetchCategories() }
        taskLocalDataSource.applyServerData(tasks = tasks.await(), categories = categories.await())
    }
}
