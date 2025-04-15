package com.football.model.remoteConfig


import com.google.gson.annotations.SerializedName

data class InAppUpdate(
    @SerializedName("enable_in_app_update")
    val enableInAppUpdate: Boolean?, // true
    @SerializedName("force_update_version_code")
    val forceUpdateVersionCode: Long?, // 2
    @SerializedName("flexible_update_version_code")
    val flexibleUpdateVersionCode: Long?, // 2
    @SerializedName("update_type")
    val updateType: String? // IMMEDIATE
)