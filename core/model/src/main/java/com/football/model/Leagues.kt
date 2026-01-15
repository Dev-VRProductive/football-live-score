package com.football.model


import com.football.model.Leagues.Response.Country
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CountryLeagues(
    @SerialName("response") var response: List<Leagues.Response?>? = listOf(),
    @SerialName("country") val country: Country? = Country(),
) : ListItem

@Serializable
data class Leagues(
    @SerialName("response") var response: List<Response?>? = listOf(),
    @SerialName("timeStamp") var timeStamp: Long = 0
) {
    @Serializable
    data class Response(
        @SerialName("country") val country: Country? = Country(),
        @SerialName("league") val league: League? = League(),
        @SerialName("seasons") val seasons: List<Season?>? = listOf()
    ) : ListItem {
        @Serializable
        data class Country(
            @SerialName("code") val code: String? = "",
            @SerialName("flag") val flag: String? = "",
            @SerialName("name") val name: String? = ""
        )

        @Serializable
        data class Season(
            @SerialName("coverage") val coverage: Coverage? = Coverage(),
            @SerialName("current") val current: Boolean? = false,
            @SerialName("end") val end: String? = "",
            @SerialName("start") val start: String? = "",
            @SerialName("year") val year: Int? = 0
        ) {
            @Serializable
            data class Coverage(
                @SerialName("fixtures") val fixtures: Fixtures? = Fixtures(),
                @SerialName("injuries") val injuries: Boolean? = false,
                @SerialName("odds") val odds: Boolean? = false,
                @SerialName("players") val players: Boolean? = false,
                @SerialName("predictions") val predictions: Boolean? = false,
                @SerialName("standings") val standings: Boolean? = false,
                @SerialName("top_assists") val topAssists: Boolean? = false,
                @SerialName("top_cards") val topCards: Boolean? = false,
                @SerialName("top_scorers") val topScorers: Boolean? = false
            ) {
                @Serializable
                data class Fixtures(
                    @SerialName("events") val events: Boolean? = false,
                    @SerialName("lineups") val lineups: Boolean? = false,
                    @SerialName("statistics_fixtures") val statisticsFixtures: Boolean? = false,
                    @SerialName("statistics_players") val statisticsPlayers: Boolean? = false
                )
            }
        }
    }
}