package com.football.score.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity("following_players")
@Serializable
data class Player(
    @SerialName("age") val age: Int? = 0,
    @PrimaryKey
    @SerialName("id") val id: Int? = 0,
    @SerialName("name") val name: String? = "",
    @SerialName("number") val number: Int? = null,
    @SerialName("photo") val photo: String? = "",
    @SerialName("position") val position: String? = "",
    @SerialName("synced") val synced: Boolean = false
) {
    constructor() : this(0, 0, "", 0, "", "", false)

}