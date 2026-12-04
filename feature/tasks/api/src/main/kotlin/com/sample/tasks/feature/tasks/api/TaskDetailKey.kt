package com.sample.tasks.feature.tasks.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class TaskDetailKey(val taskId: String) : NavKey
