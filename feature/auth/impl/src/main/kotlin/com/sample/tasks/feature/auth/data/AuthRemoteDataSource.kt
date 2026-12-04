package com.sample.tasks.feature.auth.data

interface AuthRemoteDataSource {
    suspend fun signIn(email: String, password: String): StoredSession
}
