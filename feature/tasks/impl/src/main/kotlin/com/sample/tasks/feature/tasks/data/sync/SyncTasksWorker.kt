package com.sample.tasks.feature.tasks.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sample.tasks.core.domain.error.BadRequestException
import com.sample.tasks.core.domain.error.ConflictException
import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.core.domain.error.NoConnectionException
import com.sample.tasks.core.domain.error.NotFoundException
import com.sample.tasks.core.domain.error.ServerErrorException
import com.sample.tasks.core.domain.error.UnauthorizedException
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.feature.auth.api.SessionRepository
import com.sample.tasks.feature.tasks.domain.TaskRepository
import kotlinx.coroutines.flow.first

class SyncTasksWorker(
    context: Context,
    params: WorkerParameters,
    private val sessionRepository: SessionRepository,
    private val taskRepository: TaskRepository,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Signed out: nothing to sync. The stored session is awaited first, because in a process started by
        // WorkManager it is still loading and without it the request has no token.
        if (sessionRepository.observeSession().first() == null) return Result.success()
        return when (val result = taskRepository.sync()) {
            // A change saved after the last round must not wait for the next periodic sync.
            is DataResult.Success -> if (taskRepository.hasPendingChanges()) Result.retry() else Result.success()

            is DataResult.Error -> when (result.exception) {
                is NoConnectionException, is ServerErrorException -> Result.retry()

                is UnauthorizedException,
                is BadRequestException,
                is NotFoundException,
                is ConflictException,
                is InternalErrorException,
                -> Result.failure()
            }
        }
    }
}
