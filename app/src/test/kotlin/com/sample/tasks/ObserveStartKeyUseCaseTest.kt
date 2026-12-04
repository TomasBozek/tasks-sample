package com.sample.tasks

import com.sample.tasks.FakeOnboardingRepository
import com.sample.tasks.FakeSessionRepository
import com.sample.tasks.feature.auth.api.OnboardingKey
import com.sample.tasks.feature.auth.api.Session
import com.sample.tasks.feature.auth.api.SignInKey
import com.sample.tasks.tabs.TabsKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveStartKeyUseCaseTest {

    private val onboardingRepository = FakeOnboardingRepository()
    private val sessionRepository = FakeSessionRepository()
    private val observeStartKeyUseCase = ObserveStartKeyUseCase(onboardingRepository, sessionRepository)

    @Test
    fun `onboarding comes first, even with a stored session`() = runTest {
        sessionRepository.session.value = Session(email = "demo@tasks.example")

        assertEquals(OnboardingKey, observeStartKeyUseCase().first())
    }

    @Test
    fun `finished onboarding without a session starts at sign in`() = runTest {
        onboardingRepository.isFinished.value = true

        assertEquals(SignInKey, observeStartKeyUseCase().first())
    }

    @Test
    fun `finished onboarding with a session starts signed in`() = runTest {
        onboardingRepository.isFinished.value = true
        sessionRepository.session.value = Session(email = "demo@tasks.example")

        assertEquals(TabsKey, observeStartKeyUseCase().first())
    }
}
