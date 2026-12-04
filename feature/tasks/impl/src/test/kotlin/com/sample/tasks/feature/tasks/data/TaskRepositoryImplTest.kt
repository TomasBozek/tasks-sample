package com.sample.tasks.feature.tasks.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.core.domain.error.NoConnectionException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.tasks.data.local.RoomTaskLocalDataSource
import com.sample.tasks.feature.tasks.data.local.TasksDatabase
import com.sample.tasks.feature.tasks.data.model.RemoteTask
import com.sample.tasks.feature.tasks.domain.TaskSyncScheduler
import com.sample.tasks.feature.tasks.domain.model.SyncState
import com.sample.tasks.feature.tasks.domain.model.TaskSyncStatus
import com.sample.tasks.feature.tasks.testCategory
import com.sample.tasks.feature.tasks.testClock
import com.sample.tasks.feature.tasks.testTask
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskRepositoryImplTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        TasksDatabase::class.java,
    )
        .allowMainThreadQueries()
        .build()
    private val remote = FakeTaskRemoteDataSource()
    private val local = RoomTaskLocalDataSource(database.taskDao())
    private val repository = TaskRepositoryImpl(
        taskRemoteDataSource = remote,
        taskLocalDataSource = local,
        taskSyncScheduler = FakeTaskSyncScheduler(),
        clock = testClock,
    )

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `saved task is uploaded and becomes synced`() = runTest {
        repository.saveTask(testTask(id = "a"))

        repository.sync()

        assertEquals(TaskSyncStatus.SYNCED, repository.getTask("a")?.syncStatus)
        assertEquals(1, remote.serverTasks["a"]?.version)
    }

    @Test
    fun `failed sync keeps cached tasks and pending changes`() = runTest {
        remote.serverTasks["a"] = RemoteTask(testTask(id = "a"), version = 1)
        remote.categories += testCategory()
        repository.sync()
        repository.saveTask(testTask(id = "b"))
        remote.failure = NoConnectionException()

        val result = repository.sync()

        assertTrue(result is DataResult.Error)
        assertEquals(setOf("a", "b"), repository.observeTasks().first().map { it.id }.toSet())
        assertEquals(TaskSyncStatus.PENDING, repository.getTask("b")?.syncStatus)
    }

    @Test
    fun `task edited during its upload is uploaded again in the same sync`() = runTest {
        repository.saveTask(testTask(id = "a", title = "First"))
        remote.onUpsert = { task ->
            if (task.title == "First") repository.saveTask(task.copy(title = "Second"))
        }

        repository.sync()

        assertEquals("Second", remote.serverTasks["a"]?.task?.title)
        assertEquals(TaskSyncStatus.SYNCED, repository.getTask("a")?.syncStatus)
    }

    @Test
    fun `conflict replaces the local task with the server copy`() = runTest {
        remote.serverTasks["a"] = RemoteTask(testTask(id = "a", title = "Original"), version = 1)
        repository.sync()
        remote.serverTasks["a"] = RemoteTask(testTask(id = "a", title = "Changed elsewhere"), version = 2)
        repository.saveTask(testTask(id = "a", title = "Changed here"))

        repository.sync()

        val task = repository.getTask("a")
        assertEquals("Changed elsewhere", task?.title)
        assertTrue(task?.isChangedElsewhere == true)
    }

    @Test
    fun `task deleted during a conflicting upload comes back as the server copy`() = runTest {
        remote.serverTasks["a"] = RemoteTask(testTask(id = "a", title = "Original"), version = 1)
        repository.sync()
        remote.serverTasks["a"] = RemoteTask(testTask(id = "a", title = "Changed elsewhere"), version = 2)
        repository.saveTask(testTask(id = "a", title = "Changed here"))
        remote.onUpsert = { repository.deleteTask("a") }

        repository.sync()

        assertEquals("Changed elsewhere", repository.getTask("a")?.title)
        assertEquals(2, remote.serverTasks["a"]?.version)
    }

    @Test
    fun `delete of a task changed elsewhere brings back the server copy`() = runTest {
        remote.serverTasks["a"] = RemoteTask(testTask(id = "a", title = "Original"), version = 1)
        repository.sync()
        remote.serverTasks["a"] = RemoteTask(testTask(id = "a", title = "Changed elsewhere"), version = 2)
        repository.deleteTask("a")

        repository.sync()

        val task = repository.getTask("a")
        assertEquals("Changed elsewhere", task?.title)
        assertTrue(task?.isChangedElsewhere == true)
        assertEquals(2, remote.serverTasks["a"]?.version)
    }

    @Test
    fun `synced task the server no longer has is deleted`() = runTest {
        remote.serverTasks["a"] = RemoteTask(testTask(id = "a"), version = 1)
        repository.sync()
        remote.serverTasks.clear()

        repository.sync()

        assertNull(repository.getTask("a"))
    }

    @Test
    fun `rejected task is marked failed and the others continue`() = runTest {
        repository.saveTask(testTask(id = "bad"))
        repository.saveTask(testTask(id = "good"))
        remote.rejectedTaskIds = setOf("bad")

        repository.sync()

        assertEquals(TaskSyncStatus.FAILED, repository.getTask("bad")?.syncStatus)
        assertEquals(TaskSyncStatus.SYNCED, repository.getTask("good")?.syncStatus)
    }

    @Test
    fun `task that fails for an unexpected reason is marked failed and the others continue`() = runTest {
        repository.saveTask(testTask(id = "bad"))
        repository.saveTask(testTask(id = "good"))
        remote.rejectedTaskIds = setOf("bad")
        remote.rejection = InternalErrorException()

        val result = repository.sync()

        assertTrue(result is DataResult.Success)
        assertEquals(TaskSyncStatus.FAILED, repository.getTask("bad")?.syncStatus)
        assertEquals(TaskSyncStatus.SYNCED, repository.getTask("good")?.syncStatus)
    }

    @Test
    fun `cancelled sync keeps the state of the last finished one`() = runTest {
        repository.sync()
        repository.saveTask(testTask(id = "a"))
        val uploadStarted = CompletableDeferred<Unit>()
        remote.onUpsert = {
            uploadStarted.complete(Unit)
            awaitCancellation()
        }
        val sync = launch { repository.sync() }
        uploadStarted.await()

        sync.cancelAndJoin()

        assertEquals(SyncState.Synced, repository.observeSyncState().first())
    }

    @Test
    fun `rejected change is kept by later syncs`() = runTest {
        remote.serverTasks["a"] = RemoteTask(testTask(id = "a", title = "Original"), version = 1)
        repository.sync()
        repository.saveTask(testTask(id = "a", title = "Rejected"))
        remote.rejectedTaskIds = setOf("a")
        repository.sync()

        repository.sync()

        val task = repository.getTask("a")
        assertEquals("Rejected", task?.title)
        assertEquals(TaskSyncStatus.FAILED, task?.syncStatus)
    }

    @Test
    fun `rejected delete is marked failed`() = runTest {
        remote.serverTasks["a"] = RemoteTask(testTask(id = "a"), version = 1)
        repository.sync()
        repository.deleteTask("a")
        remote.rejectedTaskIds = setOf("a")

        repository.sync()

        assertEquals(TaskSyncStatus.FAILED, repository.getTask("a")?.syncStatus)
    }

    @Test
    fun `deleted task is removed after the server confirms`() = runTest {
        remote.serverTasks["a"] = RemoteTask(testTask(id = "a"), version = 1)
        repository.sync()

        repository.deleteTask("a")
        val tasksBeforeSync = repository.observeTasks().first()
        repository.sync()

        assertTrue(tasksBeforeSync.isEmpty())
        assertNull(repository.getTask("a"))
        assertTrue(remote.serverTasks.isEmpty())
    }

    private class FakeTaskSyncScheduler : TaskSyncScheduler {
        override fun scheduleSync() = Unit

        override fun cancelSync() = Unit
    }
}
