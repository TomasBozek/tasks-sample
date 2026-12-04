package com.sample.tasks.feature.settings.data

import com.sample.tasks.feature.settings.api.ThemeMode
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StoredSettings(@SerialName("themeMode") val themeMode: String = ThemeMode.SYSTEM.name)
