package com.football.model.remoteConfig


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class AdUnitsItem(
    @SerialName("adUnit")
    val adUnit: String?,
    @SerialName("key")
    val key: String?, // H2H_LISTING_AD_UNIT
    @SerialName("secondary_value")
    val secondaryValue: String? // 2,4,8
)