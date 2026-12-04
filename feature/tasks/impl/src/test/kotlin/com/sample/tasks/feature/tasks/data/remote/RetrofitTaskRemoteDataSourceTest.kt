package com.sample.tasks.feature.tasks.data.remote

import com.sample.tasks.feature.tasks.data.model.DeleteResult
import com.sample.tasks.feature.tasks.data.model.UpsertResult
import com.sample.tasks.feature.tasks.testTask
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response

class RetrofitTaskRemoteDataSourceTest {

    private val taskApi = FakeTaskApi()
    private val dataSource = RetrofitTaskRemoteDataSource(taskApi, FakeCategoryApi(), Json)

    @Test
    fun `a 409 on upload returns the server copy as a conflict`() = runTest {
        taskApi.putResponse = Response.error(409, SERVER_TASK_JSON.toResponseBody("application/json".toMediaType()))

        val result = dataSource.upsertTask(testTask(id = "a", title = "Mine"), baseVersion = 1)

        val serverTask = (result as UpsertResult.Conflict).serverTask
        assertEquals("Theirs", serverTask.task.title)
        assertEquals(2, serverTask.version)
    }

    @Test
    fun `a 409 on delete returns the server copy as a conflict`() = runTest {
        taskApi.deleteResponse = Response.error(409, SERVER_TASK_JSON.toResponseBody("application/json".toMediaType()))

        val result = dataSource.deleteTask(taskId = "a", baseVersion = 1)

        assertEquals("Theirs", (result as DeleteResult.Conflict).serverTask.task.title)
    }

    @Test
    fun `a 404 on delete counts as deleted`() = runTest {
        taskApi.deleteResponse = Response.error(404, "".toResponseBody(null))

        val result = dataSource.deleteTask(taskId = "a", baseVersion = 1)

        assertEquals(DeleteResult.Deleted, result)
    }

    private class FakeTaskApi : TaskApi {
        var putResponse: Response<TaskDto> = Response.error(500, "".toResponseBody(null))
        var deleteResponse: Response<Unit> = Response.success(Unit)

        override suspend fun getTasks(): List<TaskDto> = emptyList()

        override suspend fun putTask(taskId: String, body: TaskUpsertDto): Response<TaskDto> = putResponse

        override suspend fun deleteTask(taskId: String, version: Int?): Response<Unit> = deleteResponse
    }

    private class FakeCategoryApi : CategoryApi {
        override suspend fun getCategories(): List<CategoryDto> = emptyList()
    }

    private companion object {
        const val SERVER_TASK_JSON =
            """{"id":"a","title":"Theirs","updatedAt":"2026-11-29T10:00:00Z","version":2}"""
    }
}
