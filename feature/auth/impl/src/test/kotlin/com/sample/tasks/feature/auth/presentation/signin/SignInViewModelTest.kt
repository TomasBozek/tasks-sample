package com.sample.tasks.feature.auth.presentation.signin

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.sample.tasks.core.domain.error.UnauthorizedException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.presentation.text.UiText
import com.sample.tasks.core.testing.FakeAnalytics
import com.sample.tasks.core.testing.MainDispatcherRule
import com.sample.tasks.feature.auth.R
import com.sample.tasks.feature.auth.api.Session
import com.sample.tasks.feature.auth.domain.AuthRepository
import com.sample.tasks.feature.auth.domain.usecase.SignInUseCase
import com.sample.tasks.feature.auth.domain.usecase.ValidateSignInUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SignInViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val authRepository = FakeAuthRepository()

    private val viewModel by lazy {
        SignInViewModel(
            savedStateHandle = SavedStateHandle(),
            authRepository = authRepository,
            validateSignInUseCase = ValidateSignInUseCase(),
            signInUseCase = SignInUseCase(authRepository, FakeAnalytics()),
        )
    }

    @Test
    fun `wrong credentials from the server show their own message`() = runTest(mainDispatcherRule.testDispatcher) {
        authRepository.signInResult = DataResult.Error(UnauthorizedException())

        viewModel.state.test {
            advanceUntilIdle()
            enter(state = expectMostRecentItem(), email = "demo@tasks.example", password = "wrong-password")

            viewModel.onIntent(SignInIntent.SignInClicked)
            advanceUntilIdle()

            val state = expectMostRecentItem()
            assertEquals(UiText.Resource(R.string.auth_error_wrong_credentials), state.error)
            assertFalse(state.isSigningIn)
        }
    }

    @Test
    fun `an invalid form is not sent`() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.state.test {
            advanceUntilIdle()
            enter(state = expectMostRecentItem(), email = "not-an-email", password = "short")

            viewModel.onIntent(SignInIntent.SignInClicked)
            advanceUntilIdle()

            val state = expectMostRecentItem()
            assertEquals(UiText.Resource(R.string.auth_error_invalid_email), state.emailError)
            assertEquals(UiText.Plural(R.plurals.auth_error_short_password, 8), state.passwordError)
            assertEquals(0, authRepository.signInCount)
        }
    }

    @Test
    fun `a field error goes away once the field is fixed`() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.state.test {
            advanceUntilIdle()
            enter(state = expectMostRecentItem(), email = "not-an-email", password = "tasks1234")
            viewModel.onIntent(SignInIntent.SignInClicked)
            advanceUntilIdle()
            val rejected = expectMostRecentItem()

            enter(state = rejected, email = "demo@tasks.example", password = "tasks1234")
            advanceUntilIdle()

            assertEquals(UiText.Resource(R.string.auth_error_invalid_email), rejected.emailError)
            assertNull(expectMostRecentItem().emailError)
        }
    }

    @Test
    fun `tapping sign in twice sends one request`() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.state.test {
            advanceUntilIdle()
            enter(state = expectMostRecentItem(), email = "demo@tasks.example", password = "tasks1234")

            viewModel.onIntent(SignInIntent.SignInClicked)
            viewModel.onIntent(SignInIntent.SignInClicked)
            advanceUntilIdle()

            assertEquals(1, authRepository.signInCount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `an expired session prefills its e-mail`() = runTest(mainDispatcherRule.testDispatcher) {
        authRepository.expiredSessionEmail.value = "demo@tasks.example"

        viewModel.state.test {
            advanceUntilIdle()

            val state = expectMostRecentItem()
            assertTrue(state.isSessionExpired)
            assertEquals("demo@tasks.example", state.emailField.text.toString())
        }
    }

    private fun enter(state: SignInState, email: String, password: String) {
        state.emailField.setTextAndPlaceCursorAtEnd(email)
        state.passwordField.setTextAndPlaceCursorAtEnd(password)
        Snapshot.sendApplyNotifications()
    }

    private class FakeAuthRepository : AuthRepository {
        val expiredSessionEmail = MutableStateFlow<String?>(null)
        var signInResult: DataResult<Unit> = DataResult.Success(Unit)
        var signInCount = 0
            private set

        override fun observeExpiredSessionEmail(): Flow<String?> = expiredSessionEmail

        override suspend fun signIn(email: String, password: String): DataResult<Unit> {
            signInCount++
            return signInResult
        }

        override fun observeSession(): Flow<Session?> = flowOf(null)

        override suspend fun hasUnsentChanges(): Boolean = false

        override suspend fun signOut(): DataResult<Unit> = DataResult.Success(Unit)
    }
}
