package com.sample.tasks.feature.settings.domain.usecase

import com.sample.tasks.core.domain.analytics.Analytics
import com.sample.tasks.core.domain.analytics.AnalyticsEvent
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.auth.api.SessionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async

class SignOutUseCase(
    private val sessionRepository: SessionRepository,
    private val analytics: Analytics,
    private val applicationScope: CoroutineScope,
) {

    // Ending the session closes the screen that started the sign out, so it must not cancel the rest.
    suspend operator fun invoke(): DataResult<Unit> = applicationScope.async {
        sessionRepository.signOut().also { result ->
            if (result is DataResult.Success) analytics.logEvent(AnalyticsEvent.SignedOut)
        }
    }.await()
}
