package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Leagues(
    @SerializedName("response")
    val response: List<Response?>? = listOf()
) {
    @Serializable
    data class Response(
        @SerializedName("country")
        val country: Country? = Country(),
        @SerializedName("league")
        val league: League? = League(),
        @SerializedName("seasons")
        val seasons: List<Season?>? = listOf()
    ) {
        @Serializable
        data class Country(
            @SerializedName("code")
            val code: String? = "",
            @SerializedName("flag")
            val flag: String? = "",
            @SerializedName("name")
            val name: String? = ""
        )
        @Serializable
        data class League(
            @SerializedName("id")
            val id: Int? = 0,
            @SerializedName("logo")
            val logo: String? = "",
            @SerializedName("name")
            val name: String? = "",
            @SerializedName("type")
            val type: String? = ""
        )
        @Serializable
        data class Season(
            @SerializedName("coverage")
            val coverage: Coverage? = Coverage(),
            @SerializedName("current")
            val current: Boolean? = false,
            @SerializedName("end")
            val end: String? = "",
            @SerializedName("start")
            val start: String? = "",
            @SerializedName("year")
            val year: Int? = 0
        ) {
            @Serializable
            data class Coverage(
                @SerializedName("fixtures")
                val fixtures: Fixtures? = Fixtures(),
                @SerializedName("injuries")
                val injuries: Boolean? = false,
                @SerializedName("odds")
                val odds: Boolean? = false,
                @SerializedName("players")
                val players: Boolean? = false,
                @SerializedName("predictions")
                val predictions: Boolean? = false,
                @SerializedName("standings")
                val standings: Boolean? = false,
                @SerializedName("top_assists")
                val topAssists: Boolean? = false,
                @SerializedName("top_cards")
                val topCards: Boolean? = false,
                @SerializedName("top_scorers")
                val topScorers: Boolean? = false
            ) {
                @Serializable
                data class Fixtures(
                    @SerializedName("events")
                    val events: Boolean? = false,
                    @SerializedName("lineups")
                    val lineups: Boolean? = false,
                    @SerializedName("statistics_fixtures")
                    val statisticsFixtures: Boolean? = false,
                    @SerializedName("statistics_players")
                    val statisticsPlayers: Boolean? = false
                )
            }
        }
    }
}