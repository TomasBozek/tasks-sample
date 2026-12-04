package com.sample.tasks.feature.auth.api

import com.sample.tasks.core.domain.result.DataResult
import kotlinx.coroutines.flow.Flow

interface OnboardingRepository {
    fun observeIsOnboardingFinished(): Flow<Boolean>

    suspend fun finishOnboarding(): DataResult<Unit>
}
