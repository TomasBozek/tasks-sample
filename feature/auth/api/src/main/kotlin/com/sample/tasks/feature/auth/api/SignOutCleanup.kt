package com.sample.tasks.feature.auth.api

interface SignOutCleanup {
    suspend fun hasUnsentChanges(): Boolean

    suspend fun cleanUp()
}
