package com.football.model

data class StatComparisonRow(
    val title: String,
    val leftValue: String,
    val rightValue: String,
    val leftHighlight: Boolean = false,
    val rightHighlight: Boolean = false
)

data class ResolvedLeagueSeason(
    val leagues: List<Leagues.Response> = emptyList(),
    val selectedLeague: Leagues.Response? = null,
    val selectedSeason: Leagues.Response.Season? = null
)

data class ComparisonStatsBundle(
    val topStats: List<StatComparisonRow> = emptyList(),
    val attackStats: List<StatComparisonRow> = emptyList(),
    val defenceStats: List<StatComparisonRow> = emptyList(),
    val disciplineStats: List<StatComparisonRow> = emptyList()
)
