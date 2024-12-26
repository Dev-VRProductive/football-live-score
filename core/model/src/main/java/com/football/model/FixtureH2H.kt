package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class FixtureH2H(
    @SerializedName("response") val response: List<Fixtures.Response> = listOf(),
    @SerializedName("header") val header: TopHeader = TopHeader()
) {

    @Serializable
    data class TopHeader(
        var home:Header?=Header(),
        var away:Header?=Header()
    )

    @Serializable
    data class Header(
        var matches: List<Fixtures.Response> = arrayListOf(),
        var totalWins: Int = 0,
        var totalLoss: Int = 0,
        var totalDraws: Int = 0,
        var totalMatches: Int = 0
    )
    @Serializable
    data class Response(
        @SerializedName("fixture") val fixture: Fixture?,
        @SerializedName("goals") val goals: Goals?,
        @SerializedName("league") val league: League?,
        @SerializedName("score") val score: Score?,
        @SerializedName("teams") val teams: Teams?
    ) {
        @Serializable
        data class Fixture(
            @SerializedName("date") val date: String?,
            @SerializedName("id") val id: Int?,
            @SerializedName("periods") val periods: Periods,
            @SerializedName("referee") val referee: String?,
            @SerializedName("status") val status: Status?,
            @SerializedName("timestamp") val timestamp: Long?,
            @SerializedName("timezone") val timezone: String?,
            @SerializedName("venue") val venue: Venue?
        ) {
            @Serializable
            data class Periods(
                @SerializedName("first") val first: Int?, @SerializedName("second") val second: Int?
            )

            @Serializable
            data class Status(
                @SerializedName("elapsed") val elapsed: Int?,
                @SerializedName("long") val long: String?,
                @SerializedName("short") val short: String?
            )

            @Serializable
            data class Venue(
                @SerializedName("city") val city: String?,
                @SerializedName("id") val id: Int?,
                @SerializedName("name") val name: String?
            )
        }

        @Serializable
        data class Goals(
            @SerializedName("away") val away: Int?, @SerializedName("home") val home: Int?
        )

        @Serializable
        data class League(
            @SerializedName("country") val country: String?,
            @SerializedName("flag") val flag: String?,
            @SerializedName("id") val id: Int?,
            @SerializedName("logo") val logo: String?,
            @SerializedName("name") val name: String?,
            @SerializedName("round") val round: String?,
            @SerializedName("season") val season: Int?
        )

        @Serializable
        data class Score(
            @SerializedName("extratime") val extratime: Extratime?,
            @SerializedName("fulltime") val fulltime: Extratime?,
            @SerializedName("halftime") val halftime: Extratime?,
            @SerializedName("penalty") val penalty: Extratime?
        ) {
            @Serializable
            data class Extratime(
                @SerializedName("away") val away: Int?, @SerializedName("home") val home: Int?
            )
        }

        @Serializable
        data class Teams(
            @SerializedName("away") val away: Away?, @SerializedName("home") val home: Away?
        ) {
            @Serializable
            data class Away(
                @SerializedName("id") val id: Int?,
                @SerializedName("logo") val logo: String?,
                @SerializedName("name") val name: String?,
                @SerializedName("winner") val winner: Boolean?
            )

        }
    }
}