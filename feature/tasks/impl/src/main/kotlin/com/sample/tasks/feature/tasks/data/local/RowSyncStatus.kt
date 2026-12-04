package com.sample.tasks.feature.tasks.data.local

enum class RowSyncStatus {
    SYNCED,
    PENDING_UPSERT,
    PENDING_DELETE,
    FAILED,
}
