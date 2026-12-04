package com.sample.tasks.feature.settings.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteConfigDto(
    @SerialName("maxTitleLength") val maxTitleLength: Int? = null,
    @SerialName("supportUrl") val supportUrl: String? = null,
)
