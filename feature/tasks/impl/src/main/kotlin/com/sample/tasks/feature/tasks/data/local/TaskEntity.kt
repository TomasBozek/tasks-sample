package com.sample.tasks.feature.tasks.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sample.tasks.feature.tasks.domain.model.Priority
import java.time.Instant
import java.time.LocalDate

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "note") val note: String,
    @ColumnInfo(name = "category_id") val categoryId: String?,
    @ColumnInfo(name = "priority") val priority: Priority,
    @ColumnInfo(name = "due_date") val dueDate: LocalDate?,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant,
    @ColumnInfo(name = "sync_status") val syncStatus: RowSyncStatus,
    @ColumnInfo(name = "server_version") val serverVersion: Int?,
    @ColumnInfo(name = "local_revision") val localRevision: Int,
    @ColumnInfo(name = "is_changed_elsewhere") val isChangedElsewhere: Boolean,
)
