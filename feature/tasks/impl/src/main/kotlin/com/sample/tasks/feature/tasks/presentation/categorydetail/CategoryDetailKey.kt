package com.sample.tasks.feature.tasks.presentation.categorydetail

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class CategoryDetailKey(val categoryId: String) : NavKey
