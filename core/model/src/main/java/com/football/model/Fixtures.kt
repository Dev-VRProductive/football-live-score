package com.football.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Fixtures(
    @SerialName("response")
    val response: List<Response> = emptyList(),
    @SerialName("sync")
    val sync: List<SyncItem> = emptyList()
) {

    @Immutable
    @Serializable
    data class Response(
        @SerialName("fixture")
        val fixture: Fixture?,
        @SerialName("goals")
        val goals: Goals?,
        @SerialName("league")
        val league: League?,
        @SerialName("score")
        val score: Score?,
        @SerialName("teams")
        val teams: Teams?
    ) : ListItem {

        @Serializable
        data class Fixture(
            @SerialName("date")
            val date: String?,
            @SerialName("id")
            val id: Int?,
            @SerialName("periods")
            val periods: Periods?,
            @SerialName("status")
            val status: Status?,
            @SerialName("timestamp")
            val timestamp: Long?,
            @SerialName("timezone")
            val timezone: String?,
            @SerialName("venue")
            val venue: Venue?
        ) {

            @Serializable
            data class Periods(
                @SerialName("first")
                val first: Int?,
            )

            @Serializable
            data class Status(
                @SerialName("elapsed")
                val elapsed: Int?,
                @SerialName("long")
                val long: String?,
                @SerialName("short")
                val short: String?
            )

            @Serializable
            data class Venue(
                @SerialName("city")
                val city: String?,
                @SerialName("id")
                val id: Int?,
                @SerialName("name")
                val name: String?
            )
        }

        @Serializable
        data class Goals(
            @SerialName("away")
            val away: Int?,
            @SerialName("home")
            val home: Int?
        )


        @Serializable
        data class Score(
            @SerialName("extratime")
            val extratime: Extratime?,
            @SerialName("fulltime")
            val fulltime: Extratime?,
            @SerialName("halftime")
            val halftime: Extratime?,
            @SerialName("penalty")
            val penalty: Extratime? = null
        ) {

            @Serializable
            data class Extratime(
                @SerialName("away")
                val away: Int?,
                @SerialName("home")
                val home: Int?
            )


        }

        @Serializable
        data class Teams(
            @SerialName("away")
            val away: Away? = null,
            @SerialName("home")
            val home: Away? = null
        ) {

            @Serializable
            data class Away(
                @SerialName("id")
                val id: Int?,
                @SerialName("logo")
                val logo: String?,
                @SerialName("name")
                val name: String?,
                @SerialName("winner")
                val winner: Boolean?
            )


        }
    }
}

@Serializable
data class League(
    @SerialName("country")
    val country: String? = "",
    @SerialName("flag")
    val flag: String? = "",
    @SerialName("id")
    val id: Int? = 1,
    @SerialName("logo")
    val logo: String? = "",
    @SerialName("name")
    val name: String? = "",
    @SerialName("round")
    val round: String? = "",
    @SerialName("season")
    val season: Int? = -1,
    @SerialName("type")
    val type: String? = "",
)