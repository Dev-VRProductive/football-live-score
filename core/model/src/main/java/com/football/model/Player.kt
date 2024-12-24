package com.football.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Player(
    @SerializedName("id") val id: Int? = 0,
    @SerializedName("name") val name: String? = "",
    @SerializedName("photo") val photo: String? = "",
    @SerializedName("reason") val reason: String? = "",
    @SerializedName("type") val type: String? = ""
)