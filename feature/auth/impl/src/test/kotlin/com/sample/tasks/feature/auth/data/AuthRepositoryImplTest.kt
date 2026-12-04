package com.sample.tasks.feature.auth.data

import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.auth.api.SignOutCleanup
import com.sample.tasks.feature.auth.data.model.StoredSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRepositoryImplTest {

    private val events = mutableListOf<String>()
    private val local = FakeSessionLocalDataSource(events)

    @Test
    fun `every cleanup runs before the session ends`() = runTest {
        val repository =
            repository(
                FakeSignOutCleanup(name = "tasks", events = events),
                FakeSignOutCleanup(name = "settings", events = events),
            )

        repository.signOut()

        assertEquals(listOf("cleanUp tasks", "cleanUp settings", "clearSession"), events)
    }

    @Test
    fun `unsent changes in any feature are reported`() = runTest {
        val repository =
            repository(
                FakeSignOutCleanup(name = "tasks", events = events, hasUnsentChanges = true),
                FakeSignOutCleanup(name = "settings", events = events),
            )

        assertTrue(repository.hasUnsentChanges())
    }

    @Test
    fun `a different account signing in after a 401 removes the previous account's data first`() = runTest {
        val repository = repository(FakeSignOutCleanup(name = "tasks", events = events))
        local.clearSessionIfToken("t")

        repository.signIn("other@tasks.example", "password")

        assertEquals(listOf("cleanUp tasks", "saveSession other@tasks.example"), events)
    }

    @Test
    fun `a different account does not sign in while the previous account's data cannot be removed`() = runTest {
        val repository = repository(FakeSignOutCleanup(name = "tasks", events = events, fails = true))
        local.clearSessionIfToken("t")

        val result = repository.signIn("other@tasks.example", "password")

        assertTrue(result is DataResult.Error)
        assertEquals(listOf("cleanUp tasks"), events)
    }

    @Test
    fun `a failed cleanup does not keep the user signed in`() = runTest {
        val repository = repository(FakeSignOutCleanup(name = "tasks", events = events, fails = true))

        val result = repository.signOut()

        assertTrue(result is DataResult.Success)
        assertEquals(listOf("cleanUp tasks", "clearSession"), events)
    }

    @Test
    fun `the same account signing in after a 401 keeps its data`() = runTest {
        val repository = repository(FakeSignOutCleanup(name = "tasks", events = events))
        local.clearSessionIfToken("t")

        repository.signIn("demo@tasks.example", "password")

        assertEquals(listOf("saveSession demo@tasks.example"), events)
    }

    private fun repository(vararg cleanups: SignOutCleanup) = AuthRepositoryImpl(
        authRemoteDataSource = FakeAuthRemoteDataSource(),
        sessionLocalDataSource = local,
        signOutCleanups = cleanups.toList(),
    )

    private class FakeSignOutCleanup(
        private val name: String,
        private val events: MutableList<String>,
        private val hasUnsentChanges: Boolean = false,
        private val fails: Boolean = false,
    ) : SignOutCleanup {
        override suspend fun hasUnsentChanges(): Boolean = hasUnsentChanges

        override suspend fun cleanUp() {
            events += "cleanUp $name"
            if (fails) throw IllegalStateException("$name cleanup failed")
        }
    }

    private class FakeSessionLocalDataSource(private val events: MutableList<String>) : SessionLocalDataSource {
        override val session =
            MutableStateFlow<StoredSession?>(StoredSession(email = "demo@tasks.example", token = "t"))
        private val expiredSessionEmail = MutableStateFlow<String?>(null)

        override suspend fun saveSession(session: StoredSession) {
            events += "saveSession ${session.email}"
            this.session.value = session
            expiredSessionEmail.value = null
        }

        override suspend fun clearSession() {
            events += "clearSession"
            session.value = null
        }

        override suspend fun clearSessionIfToken(token: String) {
            val current = session.value
            if (current?.token == token) {
                session.value = null
                expiredSessionEmail.value = current.email
            }
        }

        override fun observeExpiredSessionEmail(): Flow<String?> = expiredSessionEmail

        override suspend fun getExpiredSessionEmail(): String? = expiredSessionEmail.value
    }

    private class FakeAuthRemoteDataSource : AuthRemoteDataSource {
        override suspend fun signIn(email: String, password: String): StoredSession =
            StoredSession(email = email, token = "token for $email")
    }
}
