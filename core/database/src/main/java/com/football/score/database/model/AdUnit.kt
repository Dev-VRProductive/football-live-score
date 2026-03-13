package com.football.score.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity(tableName = "ad_units")
@Serializable
data class AdUnit(
    @PrimaryKey
    @SerialName("key")
    @androidx.room.ColumnInfo(name = "key")
    val key: String,
    @SerialName("adUnit")
    @androidx.room.ColumnInfo(name = "ad_unit")
    val adUnit: String = "",
    @SerialName("ad_type")
    @androidx.room.ColumnInfo(name = "ad_type")
    val adType: String = "BANNER",
    @SerialName("refresh_rate")
    @androidx.room.ColumnInfo(name = "refresh_rate")
    val refreshRate: Int = 0,
    @SerialName("secondary_value")
    @androidx.room.ColumnInfo(name = "secondary_value")
    val secondaryValue: String? = null,
    @SerialName("mediators")
    @androidx.room.ColumnInfo(name = "mediators")
    val mediators: List<AdMediator>? = emptyList()
)

@Serializable
data class AdMediator(
    val id: String?,
    val mediator_name: String?,
    val unit_id: String,
    val role: String,
    val priority: Int,
    val is_bidding: Boolean
)
