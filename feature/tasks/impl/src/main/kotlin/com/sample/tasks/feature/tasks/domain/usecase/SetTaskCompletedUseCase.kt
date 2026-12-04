package com.sample.tasks.feature.tasks.domain.usecase

import com.sample.tasks.core.domain.analytics.Analytics
import com.sample.tasks.core.domain.analytics.AnalyticsEvent
import com.sample.tasks.core.domain.error.NotFoundException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.tasks.domain.TaskRepository

class SetTaskCompletedUseCase(private val taskRepository: TaskRepository, private val analytics: Analytics) {

    suspend operator fun invoke(taskId: String, isCompleted: Boolean): DataResult<Unit> {
        val task = taskRepository.getTask(taskId) ?: return DataResult.Error(NotFoundException())
        return taskRepository.saveTask(task.copy(isCompleted = isCompleted)).also { result ->
            if (isCompleted && result is DataResult.Success) analytics.logEvent(AnalyticsEvent.TaskCompleted)
        }
    }
}
