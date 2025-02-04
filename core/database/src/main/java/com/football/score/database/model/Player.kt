package com.football.score.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.football.score.database.model.League
import com.google.gson.annotations.SerializedName

@Entity("following_players")
data class Player(
    @SerializedName("age") val age: Int? = 0,
    @PrimaryKey
    @SerializedName("id") val id: Int? = 0,
    @SerializedName("name") val name: String? = "",
    @SerializedName("number") val number: Int? = null,
    @SerializedName("photo") val photo: String? = "",
    @SerializedName("position") val position: String? = "",
    @SerializedName("synced") val synced: Boolean=false
){
    constructor() : this(0, 0,"", 0,"","", false)

}