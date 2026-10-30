package com.football.score.teams.ui.detail.tabItem

import com.football.model.Fixtures

/** A team's season split for the Matches tab: results oldest → newest, then fixtures to come. */
data class TeamMatches(
    val recent: List<Fixtures.Response>,
    val upcoming: List<Fixtures.Response>,
)

sealed interface TeamMatchesUiState {
    data object Loading : TeamMatchesUiState
    data object Error : TeamMatchesUiState
    data class Success(val matches: TeamMatches) : TeamMatchesUiState
}

// Not kicked off (or never will be): these go under Upcoming, like the iOS app
private val NOT_STARTED = setOf("NS", "TBD", "PST", "CANC")

fun Fixtures.Response.hasStarted(): Boolean =
    fixture?.status?.short?.uppercase()?.let { it !in NOT_STARTED } ?: false

fun splitTeamMatches(fixtures: List<Fixtures.Response>): TeamMatches {
    val sorted = fixtures.sortedBy { it.fixture?.timestamp ?: Long.MAX_VALUE }
    val (recent, upcoming) = sorted.partition { it.hasStarted() }
    return TeamMatches(recent = recent, upcoming = upcoming)
}
