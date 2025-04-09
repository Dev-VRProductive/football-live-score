package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class FixtureLineup(
    @SerializedName("response")
    val response: List<Response> = listOf(),
) {
    @Serializable
    data class Response(
        @SerializedName("coach")
        val coach: Coach?,
        @SerializedName("formation")
        val formation: String?,
        @SerializedName("startXI")
        val startXI: List<StartXI> = listOf(),
        @SerializedName("substitutes")
        val substitutes: List<Substitute> = listOf(),
        @SerializedName("team")
        val team: Team?
    ) {
        @Serializable
        data class Coach(
            @SerializedName("id")
            val id: Int?,
            @SerializedName("name")
            val name: String?,
            @SerializedName("photo")
            val photo: String?
        )

        @Serializable
        data class StartXI(
            @SerializedName("player")
            val player: Player?
        ) {
            @Serializable
            data class Player(
                @SerializedName("grid")
                val grid: String?,
                @SerializedName("id")
                val id: Int?,
                @SerializedName("name")
                val name: String?,
                @SerializedName("number")
                val number: Int?,
                @SerializedName("pos")
                val pos: String?
            )
        }

        @Serializable
        data class Substitute(
            @SerializedName("player")
            val player: Player?
        ) {
            @Serializable
            data class Player(
                @SerializedName("grid")
                val grid: String?,
                @SerializedName("id")
                val id: Int?,
                @SerializedName("name")
                val name: String?,
                @SerializedName("number")
                val number: Int?,
                @SerializedName("pos")
                val pos: String?
            )
        }

        @Serializable
        data class Team(
            @SerializedName("colors")
            val colors: Colors?,
            @SerializedName("id")
            val id: Int?,
            @SerializedName("logo")
            val logo: String?,
            @SerializedName("name")
            val name: String?
        ) {
            @Serializable
            data class Colors(
                @SerializedName("goalkeeper")
                val goalkeeper: Goalkeeper?,
                @SerializedName("player")
                val player: Player?
            ) {
                @Serializable
                data class Goalkeeper(
                    @SerializedName("border")
                    val border: String?,
                    @SerializedName("number")
                    val number: String?,
                    @SerializedName("primary")
                    val primary: String?
                )

                @Serializable
                data class Player(
                    @SerializedName("border")
                    val border: String?,
                    @SerializedName("number")
                    val number: String?,
                    @SerializedName("primary")
                    val primary: String?
                )
            }
        }
    }
}