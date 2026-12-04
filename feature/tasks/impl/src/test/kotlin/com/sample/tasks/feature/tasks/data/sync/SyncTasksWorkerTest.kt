package com.sample.tasks.feature.tasks.data.sync

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.sample.tasks.core.domain.error.NoConnectionException
import com.sample.tasks.core.domain.error.UnauthorizedException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.auth.api.Session
import com.sample.tasks.feature.auth.api.SessionRepository
import com.sample.tasks.feature.tasks.FakeTaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class SyncTasksWorkerTest {

    private val session = Session(email = "jan@example.com")

    @Test
    fun `sync with nothing left to upload finishes the work`() = runTest {
        assertEquals(ListenableWorker.Result.success(), workerWith(DataResult.Success(Unit)).doWork())
    }

    @Test
    fun `changes left after the sync are retried`() = runTest {
        val repository = FakeTaskRepository().apply { hasPendingChanges = true }

        val result = workerWith(repository, flowOf(session)).doWork()

        assertEquals(ListenableWorker.Result.retry(), result)
    }

    @Test
    fun `no connection is retried later`() = runTest {
        assertEquals(ListenableWorker.Result.retry(), workerWith(DataResult.Error(NoConnectionException())).doWork())
    }

    @Test
    fun `expired session fails without retrying`() = runTest {
        assertEquals(ListenableWorker.Result.failure(), workerWith(DataResult.Error(UnauthorizedException())).doWork())
    }

    @Test
    fun `sync waits until the stored session is loaded`() = runTest {
        val storedSession = MutableSharedFlow<Session?>(replay = 1)
        val repository = FakeTaskRepository()
        val result = async { workerWith(repository, storedSession).doWork() }
        runCurrent()
        val syncCountBeforeSession = repository.syncCount

        storedSession.emit(session)

        assertEquals(ListenableWorker.Result.success(), result.await())
        assertEquals(0, syncCountBeforeSession)
        assertEquals(1, repository.syncCount)
    }

    @Test
    fun `signed out user has nothing to sync`() = runTest {
        val repository = FakeTaskRepository()

        assertEquals(ListenableWorker.Result.success(), workerWith(repository, flowOf(null)).doWork())
        assertEquals(0, repository.syncCount)
    }

    private fun workerWith(result: DataResult<Unit>): SyncTasksWorker = workerWith(
        repository = FakeTaskRepository().apply { syncResult = result },
        session = flowOf(session),
    )

    private fun workerWith(repository: FakeTaskRepository, session: Flow<Session?>): SyncTasksWorker =
        TestListenableWorkerBuilder<SyncTasksWorker>(ApplicationProvider.getApplicationContext())
            .setWorkerFactory(
                object : WorkerFactory() {
                    override fun createWorker(
                        appContext: Context,
                        workerClassName: String,
                        workerParameters: WorkerParameters,
                    ) = SyncTasksWorker(
                        context = appContext,
                        params = workerParameters,
                        sessionRepository = FakeSessionRepository(session),
                        taskRepository = repository,
                    )
                },
            )
            .build()

    private class FakeSessionRepository(private val session: Flow<Session?>) : SessionRepository {
        override fun observeSession(): Flow<Session?> = session

        override suspend fun hasUnsentChanges(): Boolean = false

        override suspend fun signOut(): DataResult<Unit> = DataResult.Success(Unit)
    }
}
