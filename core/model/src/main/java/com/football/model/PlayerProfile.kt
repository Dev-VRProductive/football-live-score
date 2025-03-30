package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class PlayerProfile(
    @SerializedName("response")
    val response: List<Response?>? = listOf()
) {
    @Serializable
    data class Response(
        @SerializedName("player")
        val player: Player? = Player()
    ) : ListItem {
        @Serializable
        data class Player(
            @SerializedName("age")
            val age: Int? = 0,
            @SerializedName("birth")
            val birth: Birth? = Birth(),
            @SerializedName("firstname")
            val firstname: String? = "",
            @SerializedName("height")
            val height: String? = "",
            @SerializedName("id")
            val id: Int? = null,
            @SerializedName("lastname")
            val lastname: String? = "",
            @SerializedName("name")
            val name: String? = "",
            @SerializedName("nationality")
            val nationality: String? = "",
            @SerializedName("number")
            val number: Int? = 0,
            @SerializedName("photo")
            val photo: String? = "",
            @SerializedName("position")
            val position: String? = "",
            @SerializedName("weight")
            val weight: String? = ""
        ) {
            @Serializable
            data class Birth(
                @SerializedName("country")
                val country: String? = "",
                @SerializedName("date")
                val date: String? = "",
                @SerializedName("place")
                val place: String? = ""
            )
        }
    }
}