package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Standings(
    @SerialName("response")
    val response: List<Response?>? = listOf(),
) {
    @Serializable
    data class Response(
        @SerialName("league")
        val league: League? = League()
    ) {
        @Serializable
        data class League(
            @SerialName("country")
            val country: String? = "",
            @SerialName("flag")
            val flag: String? = "",
            @SerialName("id")
            val id: Int? = 0,
            @SerialName("logo")
            val logo: String? = "",
            @SerialName("name")
            val name: String? = "",
            @SerialName("season")
            val season: Int? = 0,
            @SerialName("standings")
            val standings: List<List<Standing>> = listOf()
        ) {
            @Serializable
            data class Standing(
                @SerialName("all")
                val all: All? = All(),
                @SerialName("away")
                val away: All? = All(),
                @SerialName("description")
                val description: String? = "",
                @SerialName("form")
                val form: String? = "",
                @SerialName("goalsDiff")
                val goalsDiff: Int? = 0,
                @SerialName("group")
                val group: String? = "",
                @SerialName("home")
                val home: All? = All(),
                @SerialName("points")
                val points: Int? = 0,
                @SerialName("rank")
                val rank: Int? = 0,
                @SerialName("status")
                val status: String? = "",
                @SerialName("team")
                val team: Team? = Team(),
                @SerialName("update")
                val update: String? = ""
            ) {
                @Serializable
                data class All(
                    @SerialName("draw")
                    val draw: Int? = 0,
                    @SerialName("goals")
                    val goals: Goals? = Goals(),
                    @SerialName("lose")
                    val lose: Int? = 0,
                    @SerialName("played")
                    val played: Int? = 0,
                    @SerialName("win")
                    val win: Int? = 0
                ) {
                    @Serializable
                    data class Goals(
                        @SerialName("against")
                        val against: Int? = 0,
                        @SerialName("for")
                        val forX: Int? = 0
                    )
                }


            }
        }
    }
}
