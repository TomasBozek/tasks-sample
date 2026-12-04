package com.sample.tasks.feature.tasks.domain

import com.sample.tasks.core.domain.error.DomainException

sealed interface SyncState {
    data object NotSynced : SyncState

    data object Synced : SyncState

    data object Running : SyncState

    data class Failed(val exception: DomainException) : SyncState
}
