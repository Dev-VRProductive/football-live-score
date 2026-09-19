package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class TeamCoach(
    @SerialName("age") val age: Int,
    @SerialName("birth") val birth: Birth,
    @SerialName("career") val career: List<Career>,
    @SerialName("firstname") val firstname: String,
    @SerialName("height") val height: String,
    @SerialName("id") val id: Int,
    @SerialName("lastname") val lastname: String,
    @SerialName("name") val name: String,
    @SerialName("nationality") val nationality: String,
    @SerialName("photo") val photo: String,
    @SerialName("team") val team: Team,
    @SerialName("weight") val weight: String
) {
    @Serializable
    data class Birth(
        @SerialName("country") val country: String,
        @SerialName("date") val date: String,
        @SerialName("place") val place: String
    )

    @Serializable
    data class Career(
        @SerialName("end") val end: String,
        @SerialName("start") val start: String,
        @SerialName("team") val team: Team
    ) {
        @Serializable
        data class Team(
            @SerialName("id") val id: Int,
            @SerialName("logo") val logo: String,
            @SerialName("name") val name: String
        )
    }

    @Serializable
    data class Team(
        @SerialName("id") val id: Int,
        @SerialName("logo") val logo: String,
        @SerialName("name") val name: String
    )
}
