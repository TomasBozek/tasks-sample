package com.sample.tasks.feature.tasks.data

import com.sample.tasks.feature.tasks.data.local.RowSyncStatus
import com.sample.tasks.feature.tasks.data.remote.TaskDto
import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.domain.model.TaskSyncStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class TaskMappersTest {

    private val dto = TaskDto(
        id = "t1",
        title = "Title",
        note = "Note",
        categoryId = "work",
        priority = "HIGH",
        dueDate = "2026-12-01",
        isCompleted = true,
        updatedAt = "2026-11-29T10:00:00Z",
        version = 4,
    )

    @Test
    fun `dto to entity to domain keeps all fields`() {
        val remote = dto.toRemoteTask()
        val entity = remote.toSyncedEntity(isChangedElsewhere = false)
        val task = entity.toDomain()

        assertEquals(4, entity.serverVersion)
        assertEquals(RowSyncStatus.SYNCED, entity.syncStatus)
        assertEquals("Title", task.title)
        assertEquals("Note", task.note)
        assertEquals("work", task.categoryId)
        assertEquals(Priority.HIGH, task.priority)
        assertEquals(LocalDate.of(2026, 12, 1), task.dueDate)
        assertTrue(task.isCompleted)
        assertEquals(Instant.parse("2026-11-29T10:00:00Z"), task.updatedAt)
        assertEquals(TaskSyncStatus.SYNCED, task.syncStatus)
    }

    @Test
    fun `missing and unknown fields get defaults`() {
        val task = TaskDto(
            id = "t1",
            title = "Title",
            priority = "URGENT",
            updatedAt = "2026-11-29T10:00:00Z",
            version = 1,
        ).toRemoteTask().task

        assertEquals("", task.note)
        assertEquals(Priority.NORMAL, task.priority)
        assertFalse(task.isCompleted)
        assertNull(task.dueDate)
    }

    @Test
    fun `domain to upsert dto carries the base version`() {
        val upsert = dto.toRemoteTask().task.toUpsertDto(baseVersion = 4)

        assertEquals(4, upsert.version)
        assertEquals("HIGH", upsert.priority)
        assertEquals("2026-12-01", upsert.dueDate)
    }
}
