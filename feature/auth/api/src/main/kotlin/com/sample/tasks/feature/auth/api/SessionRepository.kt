package com.sample.tasks.feature.auth.api

import com.sample.tasks.core.domain.result.DataResult
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun observeSession(): Flow<Session?>

    suspend fun hasUnsentChanges(): Boolean

    suspend fun signOut(): DataResult<Unit>
}
