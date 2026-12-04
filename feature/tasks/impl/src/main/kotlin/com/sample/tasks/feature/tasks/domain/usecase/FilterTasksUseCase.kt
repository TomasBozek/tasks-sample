package com.sample.tasks.feature.tasks.domain.usecase

import com.sample.tasks.feature.tasks.domain.model.StatusFilter
import com.sample.tasks.feature.tasks.domain.model.Task
import com.sample.tasks.feature.tasks.domain.model.TaskFilter
import com.sample.tasks.feature.tasks.domain.model.TaskSort
import java.text.Collator
import java.time.LocalDate

class FilterTasksUseCase {

    operator fun invoke(tasks: List<Task>, searchText: String, filter: TaskFilter, sort: TaskSort): List<Task> = tasks
        .filter { it.matches(searchText.trim()) && it.matches(filter) }
        .sortedWith(sort.comparator())

    private fun Task.matches(searchText: String): Boolean =
        searchText.isEmpty() || title.contains(searchText, ignoreCase = true) ||
            note.contains(searchText, ignoreCase = true)

    private fun Task.matches(filter: TaskFilter): Boolean {
        val statusMatches = when (filter.status) {
            StatusFilter.ALL -> true
            StatusFilter.OPEN -> !isCompleted
            StatusFilter.COMPLETED -> isCompleted
        }
        val priorityMatches = filter.priorities.isEmpty() || priority in filter.priorities
        val categoryMatches = filter.categoryIds.isEmpty() || categoryId in filter.categoryIds
        return statusMatches && priorityMatches && categoryMatches
    }

    private fun TaskSort.comparator(): Comparator<Task> = when (this) {
        TaskSort.DUE_DATE -> compareBy<Task, LocalDate?>(nullsLast()) { it.dueDate }.then(byTitle())
        TaskSort.PRIORITY -> compareByDescending<Task> { it.priority }.then(byTitle())
        TaskSort.TITLE -> byTitle()
        TaskSort.RECENTLY_CHANGED -> compareByDescending { it.updatedAt }
    }

    // The alphabet of the current language: in Czech "č" follows "c", not "z". Case does not matter.
    private fun byTitle(): Comparator<Task> =
        compareBy(Collator.getInstance().apply { strength = Collator.SECONDARY }) { it.title }
}
