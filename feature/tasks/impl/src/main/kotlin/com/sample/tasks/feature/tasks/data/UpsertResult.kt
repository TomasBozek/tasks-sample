package com.sample.tasks.feature.tasks.data

sealed interface UpsertResult {
    data class Stored(val serverTask: RemoteTask) : UpsertResult

    data class Conflict(val serverTask: RemoteTask) : UpsertResult
}
