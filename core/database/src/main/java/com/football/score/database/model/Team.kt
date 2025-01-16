package com.football.score.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity("following_teams")
data class Team(
    @SerializedName("code")
    val code: String,
    @SerializedName("country")
    val country: String,
    @SerializedName("founded")
    val founded: Int,
    @PrimaryKey
    @SerializedName("teamId")
    val teamId: Int,
    @SerializedName("logo")
    val logo: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("national")
    val national: Boolean,
    @SerializedName("synced")
    val synced: Boolean = false

)