package com.sample.tasks.feature.tasks.data

import com.sample.tasks.feature.tasks.data.local.CategoryEntity
import com.sample.tasks.feature.tasks.data.remote.CategoryDto
import com.sample.tasks.feature.tasks.domain.Category
import com.sample.tasks.feature.tasks.domain.CategoryColor

fun CategoryDto.toDomain(): Category = Category(
    id = id,
    name = name,
    color = CategoryColor.entries.find { it.name.equals(color, ignoreCase = true) } ?: CategoryColor.BLUE,
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(id = id, name = name, color = color)

fun CategoryEntity.toDomain(): Category = Category(id = id, name = name, color = color)
