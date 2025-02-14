package com.football.score.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.football.score.database.model.Player
import com.google.gson.annotations.SerializedName

@Entity("following_teams")
data class Team(
    @PrimaryKey
    @SerializedName("id")
    val id: Int,
    @SerializedName("code")
    val code: String,
    @SerializedName("country")
    val country: String,
    @SerializedName("founded")
    val founded: Int?,
    @SerializedName("logo")
    val logo: String?,
    @SerializedName("name")
    val name: String,
    @SerializedName("national")
    val national: Boolean?,
    @SerializedName("synced")
    val synced: Boolean = false

){
    constructor() : this(0,"","", 0,"","",false, false)
}