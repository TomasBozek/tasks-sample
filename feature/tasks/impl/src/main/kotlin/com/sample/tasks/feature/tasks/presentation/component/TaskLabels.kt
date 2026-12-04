package com.sample.tasks.feature.tasks.presentation.component

import androidx.annotation.StringRes
import com.sample.tasks.feature.tasks.R
import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.domain.model.StatusFilter
import com.sample.tasks.feature.tasks.domain.model.TaskSort
import com.sample.tasks.feature.tasks.domain.model.TaskSyncStatus

@StringRes
fun Priority.labelRes(): Int = when (this) {
    Priority.LOW -> R.string.tasks_priority_low
    Priority.NORMAL -> R.string.tasks_priority_normal
    Priority.HIGH -> R.string.tasks_priority_high
}

@StringRes
fun TaskSort.labelRes(): Int = when (this) {
    TaskSort.DUE_DATE -> R.string.tasks_sort_due_date
    TaskSort.PRIORITY -> R.string.tasks_sort_priority
    TaskSort.TITLE -> R.string.tasks_sort_title
    TaskSort.RECENTLY_CHANGED -> R.string.tasks_sort_recently_changed
}

@StringRes
fun StatusFilter.labelRes(): Int = when (this) {
    StatusFilter.ALL -> R.string.tasks_status_all
    StatusFilter.OPEN -> R.string.tasks_status_open
    StatusFilter.COMPLETED -> R.string.tasks_status_completed
}

@StringRes
fun TaskSyncStatus.labelRes(): Int = when (this) {
    TaskSyncStatus.SYNCED -> R.string.tasks_sync_synced
    TaskSyncStatus.PENDING -> R.string.tasks_sync_pending
    TaskSyncStatus.FAILED -> R.string.tasks_sync_failed
}
