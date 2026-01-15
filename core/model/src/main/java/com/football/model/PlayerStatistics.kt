package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlayerStatistics(
    @SerialName("response")
    val response: List<Response?>? = listOf(),
) {
    @Serializable
    data class Response(
        @SerialName("player")
        val player: Player? = Player(),
        @SerialName("statistics")
        val statistics: List<Statistic?>? = listOf()
    ) {


        @Serializable
        data class Statistic(
            @SerialName("cards")
            val cards: Cards? = Cards(),
            @SerialName("dribbles")
            val dribbles: Dribbles? = Dribbles(),
            @SerialName("duels")
            val duels: Duels? = Duels(),
            @SerialName("fouls")
            val fouls: Fouls? = Fouls(),
            @SerialName("games")
            val games: Games? = Games(),
            @SerialName("goals")
            val goals: Goals? = Goals(),
            @SerialName("league")
            val league: League? = League(),
            @SerialName("passes")
            val passes: Passes? = Passes(),
            @SerialName("penalty")
            val penalty: Penalty? = Penalty(),
            @SerialName("shots")
            val shots: Shots? = Shots(),
            @SerialName("substitutes")
            val substitutes: Substitutes? = Substitutes(),
            @SerialName("tackles")
            val tackles: Tackles? = Tackles(),
            @SerialName("team")
            val team: Team? = Team()
        ) {
            @Serializable
            data class Cards(
                @SerialName("red")
                val red: Int? = 0,
                @SerialName("yellow")
                val yellow: Int? = 0,
                @SerialName("yellowred")
                val yellowred: Int? = 0
            )

            @Serializable
            data class Dribbles(
                @SerialName("attempts")
                val attempts: Int? = 0,
                @SerialName("past")
                val past: Int? = 0,
                @SerialName("success")
                val success: Int? = 0
            )

            @Serializable
            data class Duels(
                @SerialName("total")
                val total: Int? = 0,
                @SerialName("won")
                val won: Int? = 0
            )

            @Serializable
            data class Fouls(
                @SerialName("committed")
                val committed: Int? = 0,
                @SerialName("drawn")
                val drawn: Int? = 0
            )

            @Serializable
            data class Games(
                @SerialName("appearences")
                val appearences: Int? = 0,
                @SerialName("captain")
                val captain: Boolean? = false,
                @SerialName("lineups")
                val lineups: Int? = 0,
                @SerialName("minutes")
                val minutes: Int? = 0,
                @SerialName("number")
                val number: Int? = 0,
                @SerialName("position")
                val position: String? = "",
                @Serializable(with = StringOrIntSerializer::class)
                @SerialName("rating")
                val rating: String? = ""
            )

            @Serializable

            data class Goals(
                @SerialName("assists")
                val assists: Int? = 0,
                @SerialName("conceded")
                val conceded: Int? = 0,
                @SerialName("saves")
                val saves: Int? = 0,
                @SerialName("total")
                val total: Int? = 0
            )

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
                @Serializable(with = StringOrIntSerializer::class)
                @SerialName("season")
                val season: String? = ""
            )

            @Serializable

            data class Passes(
                @SerialName("accuracy")
                val accuracy: Int? = 0,
                @SerialName("key")
                val key: Int? = 0,
                @SerialName("total")
                val total: Int? = 0
            )

            @Serializable
            data class Penalty(
                @SerialName("commited")
                val commited: Int? = 0,
                @SerialName("missed")
                val missed: Int? = 0,
                @SerialName("saved")
                val saved: Int? = 0,
                @SerialName("scored")
                val scored: Int? = 0,
                @SerialName("won")
                val won: Int? = 0
            )

            @Serializable
            data class Shots(
                @SerialName("on")
                val on: Int? = 0,
                @SerialName("total")
                val total: Int? = 0
            )

            @Serializable
            data class Substitutes(
                @SerialName("bench")
                val bench: Int? = 0,
                @SerialName("in")
                val inX: Int? = 0,
                @SerialName("out")
                val `out`: Int? = 0
            )

            @Serializable
            data class Tackles(
                @SerialName("blocks")
                val blocks: Int? = 0,
                @SerialName("interceptions")
                val interceptions: Int? = 0,
                @SerialName("total")
                val total: Int? = 0
            )

            @Serializable
            data class Team(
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