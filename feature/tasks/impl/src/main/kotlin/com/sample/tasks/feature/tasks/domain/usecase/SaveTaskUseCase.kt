package com.sample.tasks.feature.tasks.domain.usecase

import com.sample.tasks.core.domain.analytics.Analytics
import com.sample.tasks.core.domain.analytics.AnalyticsEvent
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.tasks.domain.TaskRepository
import com.sample.tasks.feature.tasks.domain.model.Task

class SaveTaskUseCase(private val taskRepository: TaskRepository, private val analytics: Analytics) {

    suspend operator fun invoke(task: Task, isNew: Boolean): DataResult<Unit> =
        taskRepository.saveTask(task.copy(title = task.title.trim(), note = task.note.trim())).also { result ->
            if (isNew && result is DataResult.Success) analytics.logEvent(AnalyticsEvent.TaskCreated)
        }
}
