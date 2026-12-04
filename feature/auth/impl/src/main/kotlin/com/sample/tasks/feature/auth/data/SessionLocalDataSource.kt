package com.sample.tasks.feature.auth.data

import com.sample.tasks.feature.auth.data.model.StoredSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow

interface SessionLocalDataSource {
    // Shared, so the HTTP client holds the token before anyone observing the session sees the change.
    val session: SharedFlow<StoredSession?>

    suspend fun saveSession(session: StoredSession)

    suspend fun clearSession()

    suspend fun clearSessionIfToken(token: String)

    fun observeExpiredSessionEmail(): Flow<String?>

    suspend fun getExpiredSessionEmail(): String?
}
