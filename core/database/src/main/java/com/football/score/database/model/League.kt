package com.football.score.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "following_leagues")
data class League(
    @PrimaryKey
    @SerializedName("leagueId")
    val leagueId: Int? = 0,
    @SerializedName("logo")
    val logo: String? = "",
    @SerializedName("name")
    val name: String? = "",
    @SerializedName("type")
    val type: String? = "",
    @SerializedName("synced")
    val synced: Boolean=false

)