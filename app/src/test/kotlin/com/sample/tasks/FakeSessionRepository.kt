package com.sample.tasks

import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.auth.api.Session
import com.sample.tasks.feature.auth.api.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSessionRepository : SessionRepository {

    val session = MutableStateFlow<Session?>(null)

    override fun observeSession(): Flow<Session?> = session

    override suspend fun hasUnsentChanges(): Boolean = false

    override suspend fun signOut(): DataResult<Unit> {
        session.value = null
        return DataResult.Success(Unit)
    }
}
