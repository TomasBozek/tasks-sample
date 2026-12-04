package com.sample.tasks.feature.tasks.presentation.categorylist

import com.sample.tasks.feature.tasks.domain.model.Category

data class CategorySummary(val category: Category, val openCount: Int)
