package com.football.score.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity("following_teams")
@Serializable
data class Team(
    @PrimaryKey
    @SerialName("id")
    val id: Int,
    @SerialName("code")
    val code: String?,
    @SerialName("country")
    val country: String?,
    @SerialName("founded")
    val founded: Int?,
    @SerialName("logo")
    val logo: String?,
    @SerialName("name")
    val name: String?,
    @SerialName("national")
    val national: Boolean?,
    @SerialName("synced")
    val synced: Boolean = false

) {
    constructor() : this(0, "", "", 0, "", "", false, false)
}