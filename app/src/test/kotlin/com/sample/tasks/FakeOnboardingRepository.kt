package com.sample.tasks

import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.auth.api.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeOnboardingRepository : OnboardingRepository {

    val isFinished = MutableStateFlow(false)

    override fun observeIsOnboardingFinished(): Flow<Boolean> = isFinished

    override suspend fun finishOnboarding(): DataResult<Unit> {
        isFinished.value = true
        return DataResult.Success(Unit)
    }
}
