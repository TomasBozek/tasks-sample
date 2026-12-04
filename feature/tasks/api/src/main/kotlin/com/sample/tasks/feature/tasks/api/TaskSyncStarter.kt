package com.sample.tasks.feature.tasks.api

interface TaskSyncStarter {
    // Syncs now and keeps syncing periodically from then on.
    suspend fun startSync()
}
