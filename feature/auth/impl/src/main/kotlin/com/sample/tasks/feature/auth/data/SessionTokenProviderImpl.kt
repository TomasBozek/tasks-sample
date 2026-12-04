package com.sample.tasks.feature.auth.data

import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.core.domain.session.SessionTokenProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber

// Separate from AuthRepositoryImpl: the HTTP client needs it, and the repository needs the HTTP client.
class SessionTokenProviderImpl(
    private val sessionLocalDataSource: SessionLocalDataSource,
    private val applicationScope: CoroutineScope,
) : SessionTokenProvider {

    override val token: String? get() = sessionLocalDataSource.session.replayCache.firstOrNull()?.token

    // A late 401 for a token from an earlier session must not end the current one.
    override fun onUnauthorized(rejectedToken: String) {
        applicationScope.launch {
            try {
                sessionLocalDataSource.clearSessionIfToken(rejectedToken)
            } catch (exception: InternalErrorException) {
                Timber.e(exception, "Expired session cannot be cleared")
            }
        }
    }
}
