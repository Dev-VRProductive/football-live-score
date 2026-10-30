package com.football.score.league.detail.tabItem

import com.football.model.Fixtures
import com.football.model.Leagues
import com.football.model.Standings
import java.time.LocalDate

data class SeasonTeam(val name: String, val logo: String)

/**
 * How a season ended, or stands while it is played: [first] is the champion (or the leader),
 * [second] the runner-up. [points] is set for leagues, [finalScore] for cups.
 */
data class SeasonResult(
    val first: SeasonTeam,
    val second: SeasonTeam?,
    val points: Int? = null,
    val finalScore: String? = null,
)

/** Still being played: the API's current season whose end date hasn't passed. */
fun Leagues.Response.Season.isOngoing(today: LocalDate = LocalDate.now()): Boolean {
    if (current != true) return false
    val end = end?.take(10)?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return true
    return !end.isBefore(today)
}

/** Top two of the main table (the first group, for leagues split into groups or conferences). */
fun standingsResult(standings: Standings): SeasonResult? {
    val table = standings.response.orEmpty().firstNotNullOfOrNull { it?.league?.standings?.firstOrNull() }
        ?.sortedBy { it.rank ?: Int.MAX_VALUE } ?: return null
    val first = table.getOrNull(0) ?: return null
    return SeasonResult(
        first = first.toSeasonTeam() ?: return null,
        second = table.getOrNull(1)?.toSeasonTeam(),
        points = first.points,
    )
}

private val FINISHED = setOf("FT", "AET", "PEN")

/** The winner and runner-up of a cup's final, or null when [fixture] isn't a played final. */
fun finalResult(fixture: Fixtures.Response?): SeasonResult? {
    fixture ?: return null
    if (!fixture.league?.round.equals("Final", ignoreCase = true)) return null
    if (fixture.fixture?.status?.short?.uppercase() !in FINISHED) return null
    val home = fixture.teams?.home ?: return null
    val away = fixture.teams?.away ?: return null
    val (winner, loser) = when {
        home.winner == true -> home to away
        away.winner == true -> away to home
        else -> return null
    }
    return SeasonResult(
        first = SeasonTeam(winner.name.orEmpty(), winner.logo.orEmpty()),
        second = SeasonTeam(loser.name.orEmpty(), loser.logo.orEmpty()),
        finalScore = fixture.goals?.let { goals ->
            // Winner's goals first, so "2-0" reads as the champion's win; "(p)" when it went to penalties
            val (won, lost) = if (winner === home) goals.home to goals.away else goals.away to goals.home
            "${won ?: 0}-${lost ?: 0}" + if (fixture.fixture?.status?.short.equals("PEN", ignoreCase = true)) " (p)" else ""
        },
    )
}

private fun Standings.Response.League.Standing.toSeasonTeam(): SeasonTeam? =
    team?.name?.takeIf { it.isNotBlank() }?.let { SeasonTeam(it, team?.logo.orEmpty()) }
