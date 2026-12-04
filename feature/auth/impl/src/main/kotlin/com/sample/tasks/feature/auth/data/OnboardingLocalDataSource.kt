package com.sample.tasks.feature.auth.data

import kotlinx.coroutines.flow.Flow

interface OnboardingLocalDataSource {
    fun observeIsOnboardingFinished(): Flow<Boolean>

    suspend fun saveOnboardingFinished()
}
