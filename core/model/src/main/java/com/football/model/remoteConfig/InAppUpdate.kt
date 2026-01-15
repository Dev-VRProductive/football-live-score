package com.football.model.remoteConfig


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InAppUpdate(
    @SerialName("enable_in_app_update")
    val enableInAppUpdate: Boolean?, // true
    @SerialName("force_update_version_code")
    val forceUpdateVersionCode: Long?, // 2
    @SerialName("flexible_update_version_code")
    val flexibleUpdateVersionCode: Long?, // 2
    @SerialName("update_type")
    val updateType: String? // IMMEDIATE
)