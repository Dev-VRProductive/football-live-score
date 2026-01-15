package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlayerProfile(
    @SerialName("response")
    val response: List<Response?>? = listOf()
) {
    @Serializable
    data class Response(
        @SerialName("player")
        val player: Player? = Player()
    ) : ListItem {
        @Serializable
        data class Player(
            @SerialName("age")
            val age: Int? = 0,
            @SerialName("birth")
            val birth: Birth? = Birth(),
            @SerialName("firstname")
            val firstname: String? = "",
            @SerialName("height")
            val height: String? = "",
            @SerialName("id")
            val id: Int? = null,
            @SerialName("lastname")
            val lastname: String? = "",
            @SerialName("name")
            val name: String? = "",
            @SerialName("nationality")
            val nationality: String? = "",
            @SerialName("number")
            val number: Int? = 0,
            @SerialName("photo")
            val photo: String? = "",
            @SerialName("position")
            val position: String? = "",
            @SerialName("weight")
            val weight: String? = ""
        ) {
            @Serializable
            data class Birth(
                @SerialName("country")
                val country: String? = "",
                @SerialName("date")
                val date: String? = "",
                @SerialName("place")
                val place: String? = ""
            )
        }
    }
}