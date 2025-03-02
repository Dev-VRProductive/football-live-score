package com.football.model


import com.google.gson.annotations.SerializedName

data class Location(
    @SerializedName("country_full")
    var countryFullName: String? = null // Asia/Kolkata
)