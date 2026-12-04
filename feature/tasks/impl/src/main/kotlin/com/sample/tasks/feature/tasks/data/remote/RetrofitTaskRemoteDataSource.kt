package com.sample.tasks.feature.tasks.data.remote

import com.sample.tasks.core.network.safeApiCall
import com.sample.tasks.feature.tasks.data.TaskRemoteDataSource
import com.sample.tasks.feature.tasks.data.model.DeleteResult
import com.sample.tasks.feature.tasks.data.model.RemoteTask
import com.sample.tasks.feature.tasks.data.model.UpsertResult
import com.sample.tasks.feature.tasks.data.toDomain
import com.sample.tasks.feature.tasks.data.toRemoteTask
import com.sample.tasks.feature.tasks.data.toUpsertDto
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.Task
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import retrofit2.Response

class RetrofitTaskRemoteDataSource(
    private val taskApi: TaskApi,
    private val categoryApi: CategoryApi,
    private val json: Json,
) : TaskRemoteDataSource {

    override suspend fun fetchTasks(): List<RemoteTask> = safeApiCall { taskApi.getTasks().map { it.toRemoteTask() } }

    override suspend fun fetchCategories(): List<Category> = safeApiCall {
        categoryApi.getCategories().map { it.toDomain() }
    }

    override suspend fun upsertTask(task: Task, baseVersion: Int?): UpsertResult = safeApiCall {
        val response = taskApi.putTask(task.id, task.toUpsertDto(baseVersion))
        val body = response.body()
        when {
            response.isSuccessful && body != null -> UpsertResult.Stored(body.toRemoteTask())
            response.code() == CONFLICT -> UpsertResult.Conflict(response.serverTask())
            else -> throw HttpException(response)
        }
    }

    override suspend fun deleteTask(taskId: String, baseVersion: Int?): DeleteResult = safeApiCall {
        val response = taskApi.deleteTask(taskId, baseVersion)
        when {
            // Already gone counts as deleted, so a repeated delete cannot fail forever.
            response.isSuccessful || response.code() == NOT_FOUND -> DeleteResult.Deleted

            response.code() == CONFLICT -> DeleteResult.Conflict(response.serverTask())

            else -> throw HttpException(response)
        }
    }

    // A 409 carries the server's copy of the task as its body.
    private fun Response<*>.serverTask(): RemoteTask =
        json.decodeFromString<TaskDto>(errorBody()?.string().orEmpty()).toRemoteTask()

    private companion object {
        const val NOT_FOUND = 404
        const val CONFLICT = 409
    }
}
