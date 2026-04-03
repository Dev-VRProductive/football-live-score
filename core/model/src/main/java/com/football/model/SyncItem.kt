package com.football.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SyncItem(
    @SerialName("identifier")
    val identifier: String,
    @SerialName("lastUpdatedTime")
    val lastUpdatedTime: Long
)
