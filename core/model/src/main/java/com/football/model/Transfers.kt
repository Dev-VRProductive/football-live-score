package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Transfers(
    @SerialName("response")
    var response: List<Response?>? = listOf(),

    ) {
    @Serializable
    data class Response(
        @SerialName("player")
        val player: Player? = Player(),
        @SerialName("transfers")
        val transfers: List<Transfer?>? = listOf(),
        @SerialName("update")
        val update: String? = ""
    ) {
        @Serializable
        data class Transfer(
            @SerialName("date")
            val date: String? = "",
            @SerialName("teams")
            val teams: Teams? = Teams(),
            @SerialName("type")
            val type: String? = ""
        ) {
            @Serializable
            data class Teams(
                @SerialName("in")
                val inX: In? = In(),
                @SerialName("out")
                val `out`: In? = In()
            ) {
                @Serializable
                data class In(
                    @SerialName("id")
                    val id: Int? = 0,
                    @SerialName("logo")
                    val logo: String? = "",
                    @SerialName("name")
                    val name: String? = ""
                )

            }
        }
    }
}