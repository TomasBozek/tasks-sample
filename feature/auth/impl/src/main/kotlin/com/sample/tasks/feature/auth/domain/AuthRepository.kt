package com.sample.tasks.feature.auth.domain

import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.auth.api.SessionRepository
import kotlinx.coroutines.flow.Flow

interface AuthRepository : SessionRepository {
    fun observeExpiredSessionEmail(): Flow<String?>

    suspend fun signIn(email: String, password: String): DataResult<Unit>
}
