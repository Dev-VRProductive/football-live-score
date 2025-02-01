package com.football.model.remoteConfig


import com.google.gson.annotations.SerializedName

class AdUnits : ArrayList<AdUnitsItem>()

data class AdUnitsItem(
    @SerializedName("adUnit")
    val adUnit: String?,
    @SerializedName("key")
    val key: String?, // H2H_LISTING_AD_UNIT
    @SerializedName("secondary_value")
    val secondaryValue: String? // 2,4,8
)