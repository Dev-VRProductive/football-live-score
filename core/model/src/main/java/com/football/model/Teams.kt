package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Teams(
    @SerialName("response")
    val response: List<Response> = listOf(),
    var timeStamp: Long = 0
) {
    @Serializable
    data class Response(
        @SerialName("team")
        val team: Team? = null,
        @SerialName("venue")
        val venue: Venue? = null
    ) : ListItem {

        @Serializable
        data class Venue(
            @SerialName("address")
            val address: String?,
            @SerialName("capacity")
            val capacity: Int?,
            @SerialName("city")
            val city: String?,
            @SerialName("id")
            val id: Int?,
            @SerialName("image")
            val image: String?,
            @SerialName("name")
            val name: String?,
            @SerialName("surface")
            val surface: String?
        )
    }
}

@Serializable
data class Team(
    @SerialName("code")
    val code: String? = "",
    @SerialName("country")
    val country: String? = "",
    @SerialName("founded")
    val founded: Int? = -1,
    @SerialName("id")
    val id: Int? = -1,
    @SerialName("logo")
    val logo: String? = "",
    @SerialName("name")
    val name: String? = "",
    @SerialName("national")
    val national: Boolean? = false
)