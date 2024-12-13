package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Transfers(
    @SerializedName("response")
    val response: List<Response?>? = listOf(),

) {
    @Serializable
    data class Response(
        @SerializedName("player")
        val player: Player? = Player(),
        @SerializedName("transfers")
        val transfers: List<Transfer?>? = listOf(),
        @SerializedName("update")
        val update: String? = ""
    ) {
        @Serializable
        data class Player(
            @SerializedName("id")
            val id: Int? = 0,
            @SerializedName("name")
            val name: String? = ""
        )
        @Serializable
        data class Transfer(
            @SerializedName("date")
            val date: String? = "",
            @SerializedName("teams")
            val teams: Teams? = Teams(),
            @SerializedName("type")
            val type: String? = ""
        ) {
            @Serializable
            data class Teams(
                @SerializedName("in")
                val inX: In? = In(),
                @SerializedName("out")
                val `out`: In? = In()
            ) {
                @Serializable
                data class In(
                    @SerializedName("id")
                    val id: Int? = 0,
                    @SerializedName("logo")
                    val logo: String? = "",
                    @SerializedName("name")
                    val name: String? = ""
                )

            }
        }
    }
}