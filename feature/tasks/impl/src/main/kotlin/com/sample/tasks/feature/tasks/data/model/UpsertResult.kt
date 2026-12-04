package com.sample.tasks.feature.tasks.data.model

sealed interface UpsertResult {
    data class Stored(val serverTask: RemoteTask) : UpsertResult

    data class Conflict(val serverTask: RemoteTask) : UpsertResult
}
