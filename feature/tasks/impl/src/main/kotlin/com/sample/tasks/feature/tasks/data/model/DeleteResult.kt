package com.sample.tasks.feature.tasks.data.model

sealed interface DeleteResult {
    data object Deleted : DeleteResult

    data class Conflict(val serverTask: RemoteTask) : DeleteResult
}
