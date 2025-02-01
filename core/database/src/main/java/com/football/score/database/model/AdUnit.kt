package com.football.score.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "ad_units")
data class AdUnit(
    @SerializedName("adUnit")
    val adUnit: String = "", // Important: Initialize the primary key!
    @PrimaryKey
    @SerializedName("key")
    val key: String = "", // Allow null for the new column during migration
    @SerializedName("secondary_value")
    val secondaryValue: String? = null // Allow null for the new column during migration
)
