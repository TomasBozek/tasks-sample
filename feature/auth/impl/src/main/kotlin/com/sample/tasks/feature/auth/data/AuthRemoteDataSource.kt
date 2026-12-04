package com.sample.tasks.feature.auth.data

import com.sample.tasks.feature.auth.data.model.StoredSession

interface AuthRemoteDataSource {
    suspend fun signIn(email: String, password: String): StoredSession
}
