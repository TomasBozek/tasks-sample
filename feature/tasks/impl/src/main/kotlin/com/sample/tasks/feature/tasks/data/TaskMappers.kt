package com.sample.tasks.feature.tasks.data

import com.sample.tasks.feature.tasks.data.local.RowSyncStatus
import com.sample.tasks.feature.tasks.data.local.TaskEntity
import com.sample.tasks.feature.tasks.data.model.PendingChange
import com.sample.tasks.feature.tasks.data.model.RemoteTask
import com.sample.tasks.feature.tasks.data.remote.TaskDto
import com.sample.tasks.feature.tasks.data.remote.TaskUpsertDto
import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.domain.model.Task
import com.sample.tasks.feature.tasks.domain.model.TaskSyncStatus
import java.time.Instant
import java.time.LocalDate

fun TaskDto.toRemoteTask(): RemoteTask = RemoteTask(
    task = Task(
        id = id,
        title = title,
        note = note.orEmpty(),
        categoryId = categoryId,
        priority = Priority.entries.find { it.name.equals(priority, ignoreCase = true) } ?: Priority.NORMAL,
        dueDate = dueDate?.let(LocalDate::parse),
        isCompleted = isCompleted ?: false,
        updatedAt = Instant.parse(updatedAt),
        syncStatus = TaskSyncStatus.SYNCED,
    ),
    version = version,
)

fun Task.toUpsertDto(baseVersion: Int?): TaskUpsertDto = TaskUpsertDto(
    title = title,
    note = note,
    categoryId = categoryId,
    priority = priority.name,
    dueDate = dueDate?.toString(),
    isCompleted = isCompleted,
    version = baseVersion,
)

// The sync columns are placeholders: the DAO sets them for a local change, toSyncedEntity for a server copy.
fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    note = note,
    categoryId = categoryId,
    priority = priority,
    dueDate = dueDate,
    isCompleted = isCompleted,
    updatedAt = updatedAt,
    syncStatus = RowSyncStatus.PENDING_UPSERT,
    serverVersion = null,
    localRevision = 0,
    isChangedElsewhere = false,
)

fun RemoteTask.toSyncedEntity(isChangedElsewhere: Boolean): TaskEntity = task.toEntity().copy(
    syncStatus = RowSyncStatus.SYNCED,
    serverVersion = version,
    isChangedElsewhere = isChangedElsewhere,
)

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    note = note,
    categoryId = categoryId,
    priority = priority,
    dueDate = dueDate,
    isCompleted = isCompleted,
    updatedAt = updatedAt,
    syncStatus = when (syncStatus) {
        RowSyncStatus.SYNCED -> TaskSyncStatus.SYNCED
        RowSyncStatus.PENDING_UPSERT, RowSyncStatus.PENDING_DELETE -> TaskSyncStatus.PENDING
        RowSyncStatus.FAILED -> TaskSyncStatus.FAILED
    },
    isChangedElsewhere = isChangedElsewhere,
)

fun TaskEntity.toPendingChange(): PendingChange = when (syncStatus) {
    RowSyncStatus.PENDING_DELETE ->
        PendingChange.Delete(taskId = id, serverVersion = serverVersion, localRevision = localRevision)

    RowSyncStatus.PENDING_UPSERT ->
        PendingChange.Upsert(task = toDomain(), serverVersion = serverVersion, localRevision = localRevision)

    RowSyncStatus.SYNCED, RowSyncStatus.FAILED -> error("Task $id has no pending change")
}
