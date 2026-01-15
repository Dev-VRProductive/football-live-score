package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FixtureH2H(
    @SerialName("response") var response: List<Fixtures.Response> = listOf(),
    @SerialName("header") val header: TopHeader = TopHeader()
) {

    @Serializable
    data class TopHeader(
        var header: Header? = Header(),
    )

    @Serializable
    data class Header(
        var matches: List<Fixtures.Response> = arrayListOf(),
        var totalAwayWins: Int = 0,
        var totalHomeWins: Int = 0,
        var totalDraws: Int = 0,
        var totalMatches: Int = 0
    )

    @Serializable
    data class Response(
        @SerialName("fixture") val fixture: Fixture?,
        @SerialName("goals") val goals: Goals?,
        @SerialName("league") val league: League?,
        @SerialName("score") val score: Score?,
        @SerialName("teams") val teams: Teams?
    ) {
        @Serializable
        data class Fixture(
            @SerialName("date") val date: String?,
            @SerialName("id") val id: Int?,
            @SerialName("periods") val periods: Periods,
            @SerialName("referee") val referee: String?,
            @SerialName("status") val status: Status?,
            @SerialName("timestamp") val timestamp: Long?,
            @SerialName("timezone") val timezone: String?,
            @SerialName("venue") val venue: Venue?
        ) {
            @Serializable
            data class Periods(
                @SerialName("first") val first: Int?, @SerialName("second") val second: Int?
            )

            @Serializable
            data class Status(
                @SerialName("elapsed") val elapsed: Int?,
                @SerialName("long") val long: String?,
                @SerialName("short") val short: String?
            )

            @Serializable
            data class Venue(
                @SerialName("city") val city: String?,
                @SerialName("id") val id: Int?,
                @SerialName("name") val name: String?
            )
        }

        @Serializable
        data class Goals(
            @SerialName("away") val away: Int?, @SerialName("home") val home: Int?
        )

        @Serializable
        data class League(
            @SerialName("country") val country: String?,
            @SerialName("flag") val flag: String?,
            @SerialName("id") val id: Int?,
            @SerialName("logo") val logo: String?,
            @SerialName("name") val name: String?,
            @SerialName("round") val round: String?,
            @SerialName("season") val season: Int?
        )

        @Serializable
        data class Score(
            @SerialName("extratime") val extratime: Extratime?,
            @SerialName("fulltime") val fulltime: Extratime?,
            @SerialName("halftime") val halftime: Extratime?,
            @SerialName("penalty") val penalty: Extratime?
        ) {
            @Serializable
            data class Extratime(
                @SerialName("away") val away: Int?, @SerialName("home") val home: Int?
            )
        }

        @Serializable
        data class Teams(
            @SerialName("away") val away: Away?, @SerialName("home") val home: Away?
        ) {
            @Serializable
            data class Away(
                @SerialName("id") val id: Int?,
                @SerialName("logo") val logo: String?,
                @SerialName("name") val name: String?,
                @SerialName("winner") val winner: Boolean?
            )

        }
    }
}