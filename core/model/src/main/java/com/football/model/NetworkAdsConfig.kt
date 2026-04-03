package com.football.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NetworkAdsConfig(
    val placements: Map<String, NetworkAdPlacement>,
    val last_updated: Long
)

@Serializable
data class NetworkAdPlacement(
    val key: String,
    val ad_type: String,
    val refresh_rate: Int,
    val updated_at: Long,
    val secondary_value: String? = null,
    val mediators: List<NetworkAdMediator>
)

@Serializable
data class NetworkAdMediator(
    @SerialName("id")
    val id: String? = null,
    val mediator_name: String? = null,
    val unit_id: String,
    val role: String,
    val priority: Int,
    val is_bidding: Boolean
)
