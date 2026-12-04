package com.sample.tasks

import androidx.navigation3.runtime.NavKey
import com.sample.tasks.feature.auth.api.OnboardingKey
import com.sample.tasks.feature.auth.api.OnboardingRepository
import com.sample.tasks.feature.auth.api.SessionRepository
import com.sample.tasks.feature.auth.api.SignInKey
import com.sample.tasks.tabs.TabsKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

class ObserveStartKeyUseCase(
    private val onboardingRepository: OnboardingRepository,
    private val sessionRepository: SessionRepository,
) {

    operator fun invoke(): Flow<NavKey> = combine(
        onboardingRepository.observeIsOnboardingFinished(),
        sessionRepository.observeSession(),
    ) { isOnboardingFinished, session ->
        when {
            !isOnboardingFinished -> OnboardingKey
            session == null -> SignInKey
            else -> TabsKey
        }
    }.distinctUntilChanged()
}
