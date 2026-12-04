package com.sample.tasks.feature.tasks.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class TaskDao {

    fun observeTasks(): Flow<List<TaskEntity>> = observeTasksExcept(RowSyncStatus.PENDING_DELETE)

    fun observeTask(taskId: String): Flow<TaskEntity?> = observeTaskExcept(taskId, RowSyncStatus.PENDING_DELETE)

    @Query("SELECT * FROM categories ORDER BY name")
    abstract fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    abstract suspend fun getTask(taskId: String): TaskEntity?

    suspend fun getPendingTasks(): List<TaskEntity> = getTasksWithStatus(PENDING_STATUSES)

    // A screen opened before the delete must not bring the task back.
    @Transaction
    open suspend fun saveLocalChange(task: TaskEntity) {
        val existing = getTask(task.id)
        if (existing?.syncStatus == RowSyncStatus.PENDING_DELETE) return
        upsertTask(
            task.copy(
                syncStatus = RowSyncStatus.PENDING_UPSERT,
                serverVersion = existing?.serverVersion,
                localRevision = (existing?.localRevision ?: 0) + 1,
                isChangedElsewhere = false,
            ),
        )
    }

    // Soft until the server confirms, so a create whose response was lost cannot come back on the next fetch.
    @Transaction
    open suspend fun markLocallyDeleted(taskId: String) {
        val existing = getTask(taskId) ?: return
        upsertTask(
            existing.copy(syncStatus = RowSyncStatus.PENDING_DELETE, localRevision = existing.localRevision + 1),
        )
    }

    suspend fun markUploaded(taskId: String, serverVersion: Int, localRevision: Int) {
        setUploaded(
            taskId = taskId,
            serverVersion = serverVersion,
            localRevision = localRevision,
            status = RowSyncStatus.SYNCED,
        )
    }

    suspend fun markFailed(taskId: String, localRevision: Int) {
        setStatus(taskId = taskId, localRevision = localRevision, status = RowSyncStatus.FAILED)
    }

    suspend fun hasUnsentChanges(): Boolean = hasTasksExcept(RowSyncStatus.SYNCED)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    abstract suspend fun deleteTask(taskId: String)

    // Skipped when the task was changed again meanwhile; that newer change is uploaded and decided next.
    @Transaction
    open suspend fun replaceWithServerTask(task: TaskEntity, localRevision: Int) {
        if (getTask(task.id)?.localRevision == localRevision) upsertTask(task)
    }

    @Query("UPDATE tasks SET is_changed_elsewhere = 0 WHERE id = :taskId")
    abstract suspend fun dismissChangedElsewhere(taskId: String)

    @Transaction
    open suspend fun clearAll() {
        deleteAllTasks()
        deleteAllCategories()
    }

    // Only synced rows follow the server. A pending or failed change stays until it is uploaded or changed again.
    // The changed-elsewhere notice stays until the user dismisses it.
    @Transaction
    open suspend fun applyServerData(tasks: List<TaskEntity>, categories: List<CategoryEntity>) {
        deleteAllCategories()
        insertCategories(categories)

        val unsentIds = getTaskIdsExcept(RowSyncStatus.SYNCED).toSet()
        val changedElsewhereIds = getChangedElsewhereTaskIds().toSet()
        upsertTasks(
            tasks.filterNot { it.id in unsentIds }
                .map { it.copy(isChangedElsewhere = it.id in changedElsewhereIds) },
        )

        val serverIds = tasks.map { it.id }.toSet()
        deleteTasks(getTaskIds().filterNot { it in unsentIds || it in serverIds })
    }

    @Query("SELECT * FROM tasks WHERE sync_status != :hidden")
    protected abstract fun observeTasksExcept(hidden: RowSyncStatus): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :taskId AND sync_status != :hidden")
    protected abstract fun observeTaskExcept(taskId: String, hidden: RowSyncStatus): Flow<TaskEntity?>

    @Query("SELECT * FROM tasks WHERE sync_status IN (:statuses)")
    protected abstract suspend fun getTasksWithStatus(statuses: List<RowSyncStatus>): List<TaskEntity>

    // The version is always stored. The row becomes synced only if it was not edited during the upload.
    @Query(
        """
        UPDATE tasks
        SET server_version = :serverVersion,
            sync_status = CASE WHEN local_revision = :localRevision THEN :status ELSE sync_status END
        WHERE id = :taskId
        """,
    )
    protected abstract suspend fun setUploaded(
        taskId: String,
        serverVersion: Int,
        localRevision: Int,
        status: RowSyncStatus,
    )

    @Query("UPDATE tasks SET sync_status = :status WHERE id = :taskId AND local_revision = :localRevision")
    protected abstract suspend fun setStatus(taskId: String, localRevision: Int, status: RowSyncStatus)

    @Query("SELECT EXISTS(SELECT 1 FROM tasks WHERE sync_status != :status)")
    protected abstract suspend fun hasTasksExcept(status: RowSyncStatus): Boolean

    @Upsert
    protected abstract suspend fun upsertTask(task: TaskEntity)

    @Upsert
    protected abstract suspend fun upsertTasks(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks")
    protected abstract suspend fun deleteAllTasks()

    @Query("DELETE FROM categories")
    protected abstract suspend fun deleteAllCategories()

    @Insert
    protected abstract suspend fun insertCategories(categories: List<CategoryEntity>)

    @Query("SELECT id FROM tasks WHERE sync_status != :status")
    protected abstract suspend fun getTaskIdsExcept(status: RowSyncStatus): List<String>

    @Query("SELECT id FROM tasks WHERE is_changed_elsewhere = 1")
    protected abstract suspend fun getChangedElsewhereTaskIds(): List<String>

    @Query("SELECT id FROM tasks")
    protected abstract suspend fun getTaskIds(): List<String>

    @Query("DELETE FROM tasks WHERE id IN (:taskIds)")
    protected abstract suspend fun deleteTasks(taskIds: List<String>)

    private companion object {
        val PENDING_STATUSES = listOf(RowSyncStatus.PENDING_UPSERT, RowSyncStatus.PENDING_DELETE)
    }
}
