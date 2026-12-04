package com.sample.tasks.feature.tasks.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sample.tasks.feature.tasks.data.model.RemoteTask
import com.sample.tasks.feature.tasks.data.toEntity
import com.sample.tasks.feature.tasks.data.toSyncedEntity
import com.sample.tasks.feature.tasks.testCategory
import com.sample.tasks.feature.tasks.testTask
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDaoTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        TasksDatabase::class.java,
    )
        .allowMainThreadQueries()
        .build()
    private val taskDao = database.taskDao()

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `each local change raises the revision and marks the row pending`() = runTest {
        taskDao.saveLocalChange(testTask(id = "a").toEntity())
        taskDao.saveLocalChange(testTask(id = "a").toEntity())

        val entity = taskDao.getTask("a")
        assertEquals(2, entity?.localRevision)
        assertEquals(RowSyncStatus.PENDING_UPSERT, entity?.syncStatus)
    }

    @Test
    fun `upload of an older revision updates the version but keeps the row pending`() = runTest {
        taskDao.saveLocalChange(testTask(id = "a").toEntity())
        taskDao.saveLocalChange(testTask(id = "a").toEntity())

        taskDao.markUploaded(taskId = "a", serverVersion = 3, localRevision = 1)

        val entity = taskDao.getTask("a")
        assertEquals(3, entity?.serverVersion)
        assertEquals(RowSyncStatus.PENDING_UPSERT, entity?.syncStatus)
    }

    @Test
    fun `server data replaces synced rows but not pending ones`() = runTest {
        taskDao.applyServerData(
            tasks = listOf(
                RemoteTask(testTask(id = "a", title = "Old"), version = 1).toSyncedEntity(isChangedElsewhere = false),
            ),
            categories = listOf(testCategory().toEntity()),
        )
        taskDao.saveLocalChange(testTask(id = "b", title = "Mine").toEntity())

        taskDao.applyServerData(
            tasks = listOf(
                RemoteTask(testTask(id = "a", title = "New"), version = 2).toSyncedEntity(isChangedElsewhere = false),
                RemoteTask(
                    testTask(id = "b", title = "Theirs"),
                    version = 2,
                ).toSyncedEntity(isChangedElsewhere = false),
            ),
            categories = emptyList(),
        )

        assertEquals("New", taskDao.getTask("a")?.title)
        assertEquals("Mine", taskDao.getTask("b")?.title)
        assertTrue(taskDao.observeCategories().first().isEmpty())
    }

    @Test
    fun `failed rows are kept like pending ones`() = runTest {
        listOf("a", "b").forEach { id ->
            taskDao.saveLocalChange(testTask(id = id, title = "Mine").toEntity())
            taskDao.markFailed(taskId = id, localRevision = 1)
        }

        taskDao.applyServerData(
            tasks = listOf(
                RemoteTask(
                    testTask(id = "a", title = "Theirs"),
                    version = 2,
                ).toSyncedEntity(isChangedElsewhere = false),
            ),
            categories = emptyList(),
        )

        assertEquals("Mine", taskDao.getTask("a")?.title)
        assertEquals(RowSyncStatus.FAILED, taskDao.getTask("a")?.syncStatus)
        assertEquals(RowSyncStatus.FAILED, taskDao.getTask("b")?.syncStatus)
    }

    @Test
    fun `deleting a task that never reached the server waits for the server`() = runTest {
        taskDao.saveLocalChange(testTask(id = "a").toEntity())

        taskDao.markLocallyDeleted("a")

        assertEquals(RowSyncStatus.PENDING_DELETE, taskDao.getTask("a")?.syncStatus)
    }

    @Test
    fun `saving a task deleted meanwhile keeps it deleted`() = runTest {
        taskDao.saveLocalChange(testTask(id = "a").toEntity())
        taskDao.markLocallyDeleted("a")

        taskDao.saveLocalChange(testTask(id = "a", title = "Edited").toEntity())

        assertEquals(RowSyncStatus.PENDING_DELETE, taskDao.getTask("a")?.syncStatus)
    }
}
