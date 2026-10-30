package com.football.model

import com.football.model.util.StringOrIntSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Fixtures(
    @SerialName("response")
    val response: List<Response> = emptyList(),
    @SerialName("sync")
    val sync: List<SyncItem> = emptyList()
) {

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
        val teams: Teams?,
        @SerialName("events")
        val events: List<Event?>? = emptyList()
    ) : ListItem {

        @Serializable
        data class Event(
            @SerialName("assist")
            val assist: Assist? = null,
            @SerialName("comments")
            val comments: String? = null,
            @SerialName("detail")
            val detail: String? = null,
            @SerialName("player")
            val player: Player? = null,
            @SerialName("team")
            val team: Team? = null,
            @SerialName("time")
            val time: Time? = null,
            @SerialName("type")
            val type: String? = null
        ) {
            @Serializable
            data class Assist(
                @SerialName("id")
                val id: Int? = null,
                @SerialName("name")
                val name: String? = null
            )

            @Serializable
            data class Player(
                @SerialName("id")
                val id: Int? = null,
                @SerialName("name")
                val name: String? = null
            )

            @Serializable
            data class Team(
                @SerialName("id")
                val id: Int? = null,
                @SerialName("logo")
                val logo: String? = null,
                @SerialName("name")
                val name: String? = null
            )

            @Serializable
            data class Time(
                @SerialName("elapsed")
                val elapsed: Int? = null,
                @Serializable(with = StringOrIntSerializer::class)
                @SerialName("extra")
                val extra: String? = null
            )
        }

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

fun Fixtures.Response.extractLatestEvent(): Pair<String?, String?> {
    val statusShortUpper = fixture?.status?.short.orEmpty().uppercase()
    val isInProgress = statusShortUpper in listOf("1H", "HT", "2H", "ET", "BT", "P", "LIVE", "INT", "SUSP")
    if (!isInProgress || events.isNullOrEmpty()) return Pair(null, null)

    val validEvents = events.filterNotNull().filter { !it.type.isNullOrBlank() }
    if (validEvents.isEmpty()) return Pair(null, null)

    // Sort by elapsed minute and extra time
    val latest = validEvents.maxByOrNull {
        (it.time?.elapsed ?: 0) * 100 + (it.time?.extra?.toIntOrNull() ?: 0)
    } ?: return Pair(null, null)

    val minute = latest.time?.elapsed?.let { "$it'" } ?: ""
    val playerName = latest.player?.name?.takeIf { it.isNotBlank() }
    val eventType = latest.type?.trim().orEmpty()
    val detail = latest.detail?.trim().orEmpty()

    val text = when {
        eventType.equals("Goal", ignoreCase = true) -> {
            val goalSuffix = when {
                detail.contains("Own", ignoreCase = true) -> " (OG)"
                detail.contains("Penalty", ignoreCase = true) -> " (PEN)"
                detail.contains("Missed", ignoreCase = true) -> " (Missed Pen)"
                else -> ""
            }
            if (playerName != null) "⚽ $minute $playerName$goalSuffix"
            else "⚽ $minute Goal$goalSuffix"
        }
        eventType.equals("Card", ignoreCase = true) -> {
            val isRed = detail.contains("Red", ignoreCase = true)
            val icon = if (isRed) "🟥" else "🟨"
            val label = if (isRed) "Red Card" else "Yellow Card"
            if (playerName != null) "$icon $minute $playerName"
            else "$icon $minute $label"
        }
        eventType.equals("Var", ignoreCase = true) -> {
            "🖥️ $minute VAR: ${detail.ifBlank { "Decision" }}"
        }
        eventType.equals("subst", ignoreCase = true) -> {
            if (playerName != null) "🔄 $minute $playerName"
            else "🔄 $minute Substitution"
        }
        else -> {
            if (playerName != null) "$minute $playerName ($detail)"
            else "$minute $detail"
        }
    }

    return Pair(text, eventType)
}

fun Fixtures.Response.countRedCards(teamId: Int): Int {
    if (teamId == 0 || events.isNullOrEmpty()) return 0
    return events.filterNotNull().count {
        it.team?.id == teamId &&
            it.type?.equals("Card", ignoreCase = true) == true &&
            it.detail?.contains("Red", ignoreCase = true) == true
    }
}