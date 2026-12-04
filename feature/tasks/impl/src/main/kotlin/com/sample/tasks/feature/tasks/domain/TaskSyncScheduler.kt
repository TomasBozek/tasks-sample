package com.sample.tasks.feature.tasks.domain

interface TaskSyncScheduler {
    fun scheduleSync()

    fun cancelSync()
}
