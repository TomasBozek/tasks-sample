package com.sample.tasks.feature.tasks.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TaskApi {
    @GET("tasks")
    suspend fun getTasks(): List<TaskDto>

    @PUT("tasks/{taskId}")
    suspend fun putTask(@Path("taskId") taskId: String, @Body body: TaskUpsertDto): Response<TaskDto>

    @DELETE("tasks/{taskId}")
    suspend fun deleteTask(@Path("taskId") taskId: String, @Query("version") version: Int?): Response<Unit>
}
