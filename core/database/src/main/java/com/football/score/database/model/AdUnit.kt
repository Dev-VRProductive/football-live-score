package com.football.score.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity(tableName = "ad_units")
@Serializable
data class AdUnit(
    @PrimaryKey
    @SerialName("key")
    @ColumnInfo(name = "key")
    val key: String,
    @SerialName("adUnit")
    @ColumnInfo(name = "adUnit", defaultValue = "")
    val adUnit: String = "",
    @SerialName("ad_type")
    @ColumnInfo(name = "ad_type", defaultValue = "BANNER")
    val adType: String = "BANNER",
    @SerialName("refresh_rate")
    @ColumnInfo(name = "refresh_rate", defaultValue = "0")
    val refreshRate: Int = 0,
    @SerialName("secondary_value")
    @ColumnInfo(name = "secondaryValue")
    val secondaryValue: String? = null,
    @SerialName("mediators")
    @ColumnInfo(name = "mediators")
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
