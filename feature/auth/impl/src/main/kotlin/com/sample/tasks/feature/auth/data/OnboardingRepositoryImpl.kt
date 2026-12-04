package com.sample.tasks.feature.auth.data

import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.domain.result.resultOf
import com.sample.tasks.feature.auth.api.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import timber.log.Timber

class OnboardingRepositoryImpl(private val onboardingLocalDataSource: OnboardingLocalDataSource) :
    OnboardingRepository {

    override fun observeIsOnboardingFinished(): Flow<Boolean> = onboardingLocalDataSource.observeIsOnboardingFinished()
        .catch { exception ->
            Timber.e(exception, "Onboarding flag cannot be read")
            // Treated as finished: a flag that cannot be read cannot be written either, so onboarding would never
            // let the user go.
            emit(true)
        }
        .distinctUntilChanged()

    override suspend fun finishOnboarding(): DataResult<Unit> = resultOf {
        onboardingLocalDataSource.saveOnboardingFinished()
    }
}
