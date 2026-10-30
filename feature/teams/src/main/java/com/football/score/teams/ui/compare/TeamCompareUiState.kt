package com.football.score.teams.ui.compare

import com.football.common.result.Result
import com.football.model.FixtureH2H
import com.football.model.Fixtures
import com.football.model.Leagues
import com.football.model.StatComparisonRow
import com.football.model.TeamStats

data class ComparableTeam(
    val id: String = "",
    val name: String = "",
    val logo: String = "",
    val form: List<Char> = emptyList(),
    val leagues: List<Leagues.Response> = emptyList(),
    val selectedLeague: Leagues.Response? = null,
    val selectedSeason: Leagues.Response.Season? = null,
    val statsResult: Result<TeamStats?> = Result.Loading(),
    val dominantColor: Long = 0xFF4CAF50
)

data class TeamCompareUiState(
    val team1: ComparableTeam = ComparableTeam(),
    val team2: ComparableTeam? = null,
    val h2hResult: Result<FixtureH2H?> = Result.Loading(),
    val upcomingMatches: List<Fixtures.Response> = emptyList(),
    val topStats: List<StatComparisonRow> = emptyList(),
    val attackStats: List<StatComparisonRow> = emptyList(),
    val defenceStats: List<StatComparisonRow> = emptyList(),
    val disciplineStats: List<StatComparisonRow> = emptyList(),
    val isLoading: Boolean = false
)
