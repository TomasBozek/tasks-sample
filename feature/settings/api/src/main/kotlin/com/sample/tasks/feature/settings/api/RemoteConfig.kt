package com.sample.tasks.feature.settings.api

data class RemoteConfig(val maxTitleLength: Int, val supportUrl: String) {
    companion object {
        val DEFAULT = RemoteConfig(
            maxTitleLength = 120,
            supportUrl = "https://tasks.example/support",
        )
    }
}
