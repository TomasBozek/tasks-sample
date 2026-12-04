package com.sample.tasks.tabs

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.sample.tasks.R
import com.sample.tasks.feature.settings.api.SettingsKey
import com.sample.tasks.feature.tasks.api.CategoryListKey
import com.sample.tasks.feature.tasks.api.TaskListKey

enum class TopLevelDestination(val key: NavKey, val icon: ImageVector, @param:StringRes val labelRes: Int) {
    TASKS(key = TaskListKey, icon = Icons.AutoMirrored.Outlined.List, labelRes = R.string.app_label_tasks),
    CATEGORIES(key = CategoryListKey, icon = Icons.Outlined.Category, labelRes = R.string.app_label_categories),
    SETTINGS(key = SettingsKey, icon = Icons.Outlined.Settings, labelRes = R.string.app_label_settings),
}
