package com.sample.tasks.feature.tasks.domain.usecase

import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.domain.model.StatusFilter
import com.sample.tasks.feature.tasks.domain.model.TaskFilter
import com.sample.tasks.feature.tasks.domain.model.TaskSort
import com.sample.tasks.feature.tasks.testTask
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class FilterTasksUseCaseTest {

    private val filterTasks = FilterTasksUseCase()
    private val tasks = listOf(
        testTask(id = "1", title = "Buy milk", priority = Priority.LOW, dueDate = LocalDate.of(2026, 12, 3)),
        testTask(id = "2", title = "Write report", priority = Priority.HIGH, categoryId = "work", isCompleted = true),
        testTask(id = "3", title = "Call mum", priority = Priority.NORMAL, dueDate = LocalDate.of(2026, 12, 1)),
    )
    private val workAndHomeTasks = listOf(
        testTask(id = "open-work", categoryId = "work"),
        testTask(id = "completed-work", categoryId = "work", isCompleted = true),
        testTask(id = "completed-home", categoryId = "home", isCompleted = true),
    )

    @Test
    fun `search matches the title regardless of case`() {
        val result = filterTasks(tasks = tasks, searchText = "MILK", filter = TaskFilter(), sort = TaskSort.TITLE)

        assertEquals(listOf("1"), result.map { it.id })
    }

    @Test
    fun `a task must match every filter`() {
        val filter = TaskFilter(status = StatusFilter.COMPLETED, categoryIds = setOf("work"))

        val result = filterTasks(tasks = workAndHomeTasks, searchText = "", filter = filter, sort = TaskSort.TITLE)

        assertEquals(listOf("completed-work"), result.map { it.id })
    }

    @Test
    fun `title sort follows the alphabet regardless of case and accents`() {
        val titles = listOf("Zubař", "banana", "Čaj", "Apple")
        val tasks = titles.map { testTask(id = it, title = it) }

        val result = filterTasks(tasks = tasks, searchText = "", filter = TaskFilter(), sort = TaskSort.TITLE)

        assertEquals(listOf("Apple", "banana", "Čaj", "Zubař"), result.map { it.title })
    }

    @Test
    fun `due date sort puts tasks without a date last`() {
        val result = filterTasks(tasks = tasks, searchText = "", filter = TaskFilter(), sort = TaskSort.DUE_DATE)

        assertEquals(listOf("3", "1", "2"), result.map { it.id })
    }

    @Test
    fun `priority sort puts high first`() {
        val result = filterTasks(tasks = tasks, searchText = "", filter = TaskFilter(), sort = TaskSort.PRIORITY)

        assertEquals(listOf("2", "3", "1"), result.map { it.id })
    }
}
