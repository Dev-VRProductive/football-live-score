package com.football.model.remoteConfig


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class SecondaryUrl(
    @SerialName("url")
    val url: String?,
    @SerialName("key")
    val key: String?,
)