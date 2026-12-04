package com.sample.tasks.feature.tasks.data

import com.sample.tasks.feature.auth.api.SignOutCleanup
import com.sample.tasks.feature.tasks.domain.TaskRepository
import com.sample.tasks.feature.tasks.domain.TaskSyncScheduler

class TasksSignOutCleanup(
    private val taskRepository: TaskRepository,
    private val taskSyncScheduler: TaskSyncScheduler,
) : SignOutCleanup {

    override suspend fun hasUnsentChanges(): Boolean = taskRepository.hasUnsentChanges()

    override suspend fun cleanUp() {
        taskSyncScheduler.cancelSync()
        taskRepository.clearLocalData()
    }
}
