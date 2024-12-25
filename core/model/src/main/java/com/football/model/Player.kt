package com.football.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Player(
    @SerializedName("grid") val grid: String? = "",
    @SerializedName("id") val id: Int? = 0,
    @SerializedName("name") val name: String? = "",
    @SerializedName("photo") val photo: String? = "",
    @SerializedName("reason") val reason: String? = "",
    @SerializedName("type") val type: String? = "",
    @SerializedName("number") val number: Int? = 0,
    @SerializedName("pos") val pos: String? = "",
    @SerializedName("position") val position: String = "",
    @SerializedName("age") val age: String = ""
)

