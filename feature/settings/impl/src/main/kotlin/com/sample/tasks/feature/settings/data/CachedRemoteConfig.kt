package com.sample.tasks.feature.settings.data

import com.sample.tasks.feature.settings.api.RemoteConfig
import java.time.Instant

data class CachedRemoteConfig(val config: RemoteConfig, val fetchedAt: Instant)
