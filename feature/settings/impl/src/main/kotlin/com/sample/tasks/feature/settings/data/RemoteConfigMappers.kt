package com.sample.tasks.feature.settings.data

import com.sample.tasks.feature.settings.api.RemoteConfig
import com.sample.tasks.feature.settings.data.remote.RemoteConfigDto

fun RemoteConfigDto.toDomain(): RemoteConfig = RemoteConfig(
    maxTitleLength = maxTitleLength?.takeIf { it > 0 } ?: RemoteConfig.DEFAULT.maxTitleLength,
    supportUrl = supportUrl?.takeIf { it.startsWith("https://") } ?: RemoteConfig.DEFAULT.supportUrl,
)
