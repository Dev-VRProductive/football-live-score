package com.football.score.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity(tableName = "following_leagues")
@Serializable
data class League(
    @PrimaryKey
    @SerialName("id")
    val id: Int,  // Made non-nullable
    @SerialName("logo")
    val logo: String = "",
    @SerialName("name")
    val name: String = "",
    @SerialName("type")
    val type: String = "",
    @SerialName("synced")
    var synced: Boolean = false
) {
    constructor() : this(0, "", "", "", false)
}
