package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class Venue(
    @SerialName("address") val address: String,
    @SerialName("capacity") val capacity: Int,
    @SerialName("city") val city: String,
    @SerialName("country") val country: String,
    @SerialName("id") val id: Int,
    @SerialName("image") val image: String,
    @SerialName("name") val name: String,
    @SerialName("surface") val surface: String
)
