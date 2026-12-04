package com.sample.tasks.feature.tasks.presentation.component

import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.Task
import java.time.LocalDate

data class TaskItem(val task: Task, val category: Category?, val isOverdue: Boolean)

fun Task.toItem(category: Category?, today: LocalDate): TaskItem = TaskItem(
    task = this,
    category = category,
    isOverdue = !isCompleted && dueDate?.isBefore(today) == true,
)

fun List<Task>.toItems(categories: List<Category>, today: LocalDate): List<TaskItem> {
    val categoriesById = categories.associateBy { it.id }
    return map { it.toItem(category = it.categoryId?.let(categoriesById::get), today = today) }
}
