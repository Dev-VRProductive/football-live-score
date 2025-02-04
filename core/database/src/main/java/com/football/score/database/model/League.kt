package com.football.score.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "following_leagues")
data class League(
    @PrimaryKey
    @SerializedName("id")
    val id: Int? = 0,
    @SerializedName("logo")
    val logo: String? = "",
    @SerializedName("name")
    val name: String? = "",
    @SerializedName("type")
    val type: String? = "",
    @SerializedName("synced")
    var synced: Boolean=false

){
    // No-argument constructor for Firestore deserialization
    constructor() : this(0, "", "","", false)
}