package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FixtureLineup(
    @SerialName("response")
    val response: List<Response> = listOf(),
) {
    @Serializable
    data class Response(
        @SerialName("coach")
        val coach: Coach?,
        @SerialName("formation")
        val formation: String?,
        @SerialName("startXI")
        val startXI: List<StartXI> = listOf(),
        @SerialName("substitutes")
        val substitutes: List<Substitute> = listOf(),
        @SerialName("team")
        val team: Team?
    ) {
        @Serializable
        data class Coach(
            @SerialName("id")
            val id: Int?,
            @SerialName("name")
            val name: String?,
            @SerialName("photo")
            val photo: String?
        )

        @Serializable
        data class StartXI(
            @SerialName("player")
            val player: Player?
        ) {
            @Serializable
            data class Player(
                @SerialName("grid")
                val grid: String?,
                @SerialName("id")
                val id: Int?,
                @SerialName("name")
                val name: String?,
                @SerialName("number")
                val number: Int?,
                @SerialName("pos")
                val pos: String?
            )
        }

        @Serializable
        data class Substitute(
            @SerialName("player")
            val player: Player?
        ) {
            @Serializable
            data class Player(
                @SerialName("grid")
                val grid: String?,
                @SerialName("id")
                val id: Int?,
                @SerialName("name")
                val name: String?,
                @SerialName("number")
                val number: Int?,
                @SerialName("pos")
                val pos: String?
            )
        }

        @Serializable
        data class Team(
            @SerialName("colors")
            val colors: Colors?,
            @SerialName("id")
            val id: Int?,
            @SerialName("logo")
            val logo: String?,
            @SerialName("name")
            val name: String?
        ) {
            @Serializable
            data class Colors(
                @SerialName("goalkeeper")
                val goalkeeper: Goalkeeper?,
                @SerialName("player")
                val player: Player?
            ) {
                @Serializable
                data class Goalkeeper(
                    @SerialName("border")
                    val border: String?,
                    @SerialName("number")
                    val number: String?,
                    @SerialName("primary")
                    val primary: String?
                )

                @Serializable
                data class Player(
                    @SerialName("border")
                    val border: String?,
                    @SerialName("number")
                    val number: String?,
                    @SerialName("primary")
                    val primary: String?
                )
            }
        }
    }
}