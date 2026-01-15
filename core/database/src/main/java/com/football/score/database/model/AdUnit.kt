package com.football.score.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity(tableName = "ad_units")
@Serializable
data class AdUnit(
    @SerialName("adUnit")
    val adUnit: String = "", // Important: Initialize the primary key!
    @PrimaryKey
    @SerialName("key")
    val key: String = "", // Allow null for the new column during migration
    @SerialName("secondary_value")
    val secondaryValue: String? = null // Allow null for the new column during migration
)
