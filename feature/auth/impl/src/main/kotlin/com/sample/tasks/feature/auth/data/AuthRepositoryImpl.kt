package com.sample.tasks.feature.auth.data

import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.domain.result.resultOf
import com.sample.tasks.feature.auth.api.Session
import com.sample.tasks.feature.auth.api.SignOutCleanup
import com.sample.tasks.feature.auth.domain.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import timber.log.Timber

class AuthRepositoryImpl(
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val sessionLocalDataSource: SessionLocalDataSource,
    private val signOutCleanups: List<SignOutCleanup>,
) : AuthRepository {

    override fun observeSession(): Flow<Session?> = sessionLocalDataSource.session
        .map { it?.toDomain() }
        .distinctUntilChanged()

    override fun observeExpiredSessionEmail(): Flow<String?> = sessionLocalDataSource.observeExpiredSessionEmail()
        .catch { exception ->
            Timber.e(exception, "Expired session cannot be read")
            emit(null)
        }
        .distinctUntilChanged()

    // A different account must not see or upload the data left after a 401, so it signs in only once that data is gone.
    override suspend fun signIn(email: String, password: String): DataResult<Unit> = resultOf {
        val session = authRemoteDataSource.signIn(email, password)
        val expiredSessionEmail = sessionLocalDataSource.getExpiredSessionEmail()
        val isDifferentAccount = expiredSessionEmail != null && expiredSessionEmail != session.email
        if (isDifferentAccount && !cleanUpAll()) throw InternalErrorException()
        sessionLocalDataSource.saveSession(session)
    }

    override suspend fun hasUnsentChanges(): Boolean = signOutCleanups.any { it.hasUnsentChanges() }

    override suspend fun signOut(): DataResult<Unit> = resultOf {
        cleanUpAll()
        sessionLocalDataSource.clearSession()
    }

    // Every cleanup runs even when another one fails.
    private suspend fun cleanUpAll(): Boolean {
        var isComplete = true
        signOutCleanups.forEach { cleanup ->
            try {
                cleanup.cleanUp()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Timber.e(exception, "Sign-out cleanup failed")
                isComplete = false
            }
        }
        return isComplete
    }
}
