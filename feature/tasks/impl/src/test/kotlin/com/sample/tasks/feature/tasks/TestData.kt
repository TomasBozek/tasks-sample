package com.sample.tasks.feature.tasks

import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.CategoryColor
import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.domain.model.Task
import com.sample.tasks.feature.tasks.domain.model.TaskSyncStatus
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

val testClock: Clock = Clock.fixed(Instant.parse("2026-11-29T10:00:00Z"), ZoneOffset.UTC)

fun testTask(
    id: String = "task-1",
    title: String = "Task $id",
    categoryId: String? = null,
    priority: Priority = Priority.NORMAL,
    dueDate: LocalDate? = null,
    isCompleted: Boolean = false,
): Task = Task(
    id = id,
    title = title,
    note = "",
    categoryId = categoryId,
    priority = priority,
    dueDate = dueDate,
    isCompleted = isCompleted,
    updatedAt = testClock.instant(),
    syncStatus = TaskSyncStatus.SYNCED,
)

fun testCategory(): Category = Category(id = "work", name = "Work", color = CategoryColor.BLUE)
