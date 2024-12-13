package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Standings(
    @SerializedName("response")
    val response: List<Response?>? = listOf(),
) {
    @Serializable
    data class Response(
        @SerializedName("league")
        val league: League? = League()
    ) {
        @Serializable
        data class League(
            @SerializedName("country")
            val country: String? = "",
            @SerializedName("flag")
            val flag: String? = "",
            @SerializedName("id")
            val id: Int? = 0,
            @SerializedName("logo")
            val logo: String? = "",
            @SerializedName("name")
            val name: String? = "",
            @SerializedName("season")
            val season: Int? = 0,
            @SerializedName("standings")
            val standings: List<List<Standing>> = listOf()
        ) {
            @Serializable
            data class Standing(
                @SerializedName("all")
                val all: All? = All(),
                @SerializedName("away")
                val away: All? = All(),
                @SerializedName("description")
                val description: String? = "",
                @SerializedName("form")
                val form: String? = "",
                @SerializedName("goalsDiff")
                val goalsDiff: Int? = 0,
                @SerializedName("group")
                val group: String? = "",
                @SerializedName("home")
                val home: All? = All(),
                @SerializedName("points")
                val points: Int? = 0,
                @SerializedName("rank")
                val rank: Int? = 0,
                @SerializedName("status")
                val status: String? = "",
                @SerializedName("team")
                val team: Team? = Team(),
                @SerializedName("update")
                val update: String? = ""
            ) {
                @Serializable
                data class All(
                    @SerializedName("draw")
                    val draw: Int? = 0,
                    @SerializedName("goals")
                    val goals: Goals? = Goals(),
                    @SerializedName("lose")
                    val lose: Int? = 0,
                    @SerializedName("played")
                    val played: Int? = 0,
                    @SerializedName("win")
                    val win: Int? = 0
                ) {
                    @Serializable
                    data class Goals(
                        @SerializedName("against")
                        val against: Int? = 0,
                        @SerializedName("for")
                        val forX: Int? = 0
                    )
                }



                @Serializable
                data class Team(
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
