package com.sample.tasks.feature.tasks.domain.model

data class TaskFilter(
    val status: StatusFilter = StatusFilter.ALL,
    val priorities: Set<Priority> = emptySet(),
    val categoryIds: Set<String> = emptySet(),
) {
    val activeCount: Int
        get() = (if (status == StatusFilter.ALL) 0 else 1) + priorities.size + categoryIds.size
}
