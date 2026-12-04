package com.sample.tasks.feature.tasks.data.model

import com.sample.tasks.feature.tasks.domain.model.Task

sealed interface PendingChange {
    val taskId: String
    val serverVersion: Int?
    val localRevision: Int

    data class Upsert(val task: Task, override val serverVersion: Int?, override val localRevision: Int) :
        PendingChange {
        override val taskId: String get() = task.id
    }

    data class Delete(override val taskId: String, override val serverVersion: Int?, override val localRevision: Int) :
        PendingChange
}
