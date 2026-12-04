package com.sample.tasks.feature.tasks.presentation.taskedit

import com.sample.tasks.core.presentation.navigation.FullScreenKey
import kotlinx.serialization.Serializable

@Serializable
data class TaskEditKey(val taskId: String? = null, val categoryId: String? = null) : FullScreenKey
