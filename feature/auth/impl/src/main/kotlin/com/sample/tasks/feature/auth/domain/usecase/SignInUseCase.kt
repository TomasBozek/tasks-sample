package com.sample.tasks.feature.auth.domain.usecase

import com.sample.tasks.core.domain.analytics.Analytics
import com.sample.tasks.core.domain.analytics.AnalyticsEvent
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.auth.domain.AuthRepository

class SignInUseCase(private val authRepository: AuthRepository, private val analytics: Analytics) {

    suspend operator fun invoke(email: String, password: String): DataResult<Unit> =
        authRepository.signIn(email, password).also { result ->
            if (result is DataResult.Success) analytics.logEvent(AnalyticsEvent.SignedIn)
        }
}
