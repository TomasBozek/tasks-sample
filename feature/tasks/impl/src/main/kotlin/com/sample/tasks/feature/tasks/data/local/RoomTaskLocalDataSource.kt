package com.sample.tasks.feature.tasks.data.local

import android.database.sqlite.SQLiteException
import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.feature.tasks.data.TaskLocalDataSource
import com.sample.tasks.feature.tasks.data.model.PendingChange
import com.sample.tasks.feature.tasks.data.model.RemoteTask
import com.sample.tasks.feature.tasks.data.toDomain
import com.sample.tasks.feature.tasks.data.toEntity
import com.sample.tasks.feature.tasks.data.toPendingChange
import com.sample.tasks.feature.tasks.data.toSyncedEntity
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomTaskLocalDataSource(private val taskDao: TaskDao) : TaskLocalDataSource {

    override fun observeTasks(): Flow<List<Task>> = taskDao.observeTasks().map { tasks -> tasks.map { it.toDomain() } }

    override fun observeTask(taskId: String): Flow<Task?> = taskDao.observeTask(taskId).map { it?.toDomain() }

    override fun observeCategories(): Flow<List<Category>> =
        taskDao.observeCategories().map { categories -> categories.map { it.toDomain() } }

    override suspend fun getTask(taskId: String): Task? =
        taskDao.getTask(taskId)?.takeIf { it.syncStatus != RowSyncStatus.PENDING_DELETE }?.toDomain()

    override suspend fun getPendingChanges(): List<PendingChange> = taskDao.getPendingTasks().map {
        it.toPendingChange()
    }

    override suspend fun saveLocalChange(task: Task) {
        mapStorageErrors { taskDao.saveLocalChange(task.toEntity()) }
    }

    override suspend fun markLocallyDeleted(taskId: String) {
        mapStorageErrors { taskDao.markLocallyDeleted(taskId) }
    }

    override suspend fun markUploaded(taskId: String, serverVersion: Int, localRevision: Int) {
        mapStorageErrors {
            taskDao.markUploaded(taskId = taskId, serverVersion = serverVersion, localRevision = localRevision)
        }
    }

    override suspend fun markFailed(taskId: String, localRevision: Int) {
        mapStorageErrors { taskDao.markFailed(taskId, localRevision) }
    }

    override suspend fun hasUnsentChanges(): Boolean = taskDao.hasUnsentChanges()

    override suspend fun deleteTask(taskId: String) {
        mapStorageErrors { taskDao.deleteTask(taskId) }
    }

    override suspend fun replaceWithServerTask(serverTask: RemoteTask, localRevision: Int) {
        mapStorageErrors {
            taskDao.replaceWithServerTask(serverTask.toSyncedEntity(isChangedElsewhere = true), localRevision)
        }
    }

    override suspend fun dismissChangedElsewhere(taskId: String) {
        mapStorageErrors { taskDao.dismissChangedElsewhere(taskId) }
    }

    override suspend fun clearAll() {
        mapStorageErrors { taskDao.clearAll() }
    }

    override suspend fun applyServerData(tasks: List<RemoteTask>, categories: List<Category>) {
        mapStorageErrors {
            taskDao.applyServerData(
                tasks = tasks.map { it.toSyncedEntity(isChangedElsewhere = false) },
                categories = categories.map { it.toEntity() },
            )
        }
    }

    // A write can fail on a full disk or a damaged file. It is reported like any other failed call.
    private suspend fun <T> mapStorageErrors(block: suspend () -> T): T = try {
        block()
    } catch (exception: SQLiteException) {
        throw InternalErrorException(cause = exception)
    }
}
