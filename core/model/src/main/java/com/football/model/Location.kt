package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Location(
    @SerialName("country_full")
    var countryFullName: String? = null // Asia/Kolkata
)