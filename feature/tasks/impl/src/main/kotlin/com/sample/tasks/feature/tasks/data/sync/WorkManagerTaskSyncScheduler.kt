package com.sample.tasks.feature.tasks.data.sync

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.sample.tasks.feature.tasks.api.TaskSyncStarter
import com.sample.tasks.feature.tasks.domain.TaskSyncScheduler
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class WorkManagerTaskSyncScheduler(private val workManager: WorkManager) :
    TaskSyncScheduler,
    TaskSyncStarter {

    private val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    // Not REPLACE: it would cancel a running sync, which repeats until nothing is pending.
    override fun scheduleSync() {
        workManager.enqueueUniqueWork(SYNC_WORK_NAME, ExistingWorkPolicy.KEEP, syncRequest())
    }

    // A sync waiting out the backoff of an earlier failure is replaced, so opening the app syncs now.
    // REPLACE cancels only that waiting request. If it starts in between, the new request runs the sync again.
    override suspend fun startSync() {
        val isBackingOff = workManager.getWorkInfosForUniqueWorkFlow(SYNC_WORK_NAME).first()
            .any { it.state == WorkInfo.State.ENQUEUED && it.runAttemptCount > 0 }
        val policy = if (isBackingOff) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP
        workManager.enqueueUniqueWork(SYNC_WORK_NAME, policy, syncRequest())

        val periodicRequest = PeriodicWorkRequestBuilder<SyncTasksWorker>(PERIOD_HOURS, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()
        workManager.enqueueUniquePeriodicWork(
            PERIODIC_SYNC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicRequest,
        )
    }

    override fun cancelSync() {
        workManager.cancelUniqueWork(SYNC_WORK_NAME)
        workManager.cancelUniqueWork(PERIODIC_SYNC_WORK_NAME)
    }

    private fun syncRequest() = OneTimeWorkRequestBuilder<SyncTasksWorker>()
        .setConstraints(constraints)
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_SECONDS, TimeUnit.SECONDS)
        .build()

    private companion object {
        const val SYNC_WORK_NAME = "sync_tasks"
        const val PERIODIC_SYNC_WORK_NAME = "sync_tasks_periodic"
        const val BACKOFF_SECONDS = 30L
        const val PERIOD_HOURS = 6L
    }
}
