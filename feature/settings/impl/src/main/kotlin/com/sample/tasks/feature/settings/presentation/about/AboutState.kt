package com.sample.tasks.feature.settings.presentation.about

import com.sample.tasks.feature.settings.api.RemoteConfig

data class AboutState(val versionName: String = "", val supportUrl: String = RemoteConfig.DEFAULT.supportUrl)
