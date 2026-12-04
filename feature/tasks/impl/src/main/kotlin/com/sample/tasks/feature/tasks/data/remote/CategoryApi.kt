package com.sample.tasks.feature.tasks.data.remote

import retrofit2.http.GET

interface CategoryApi {
    @GET("categories")
    suspend fun getCategories(): List<CategoryDto>
}
