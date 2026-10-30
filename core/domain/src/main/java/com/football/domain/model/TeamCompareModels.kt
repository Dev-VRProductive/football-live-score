package com.football.domain.model

import com.football.common.result.Result
import com.football.model.FixtureH2H
import com.football.model.Fixtures
import com.football.model.TeamStats

data class HeadToHeadSummary(
    val h2hResult: Result<FixtureH2H?> = Result.Loading(),
    val upcomingMatches: List<Fixtures.Response> = emptyList()
)

data class TeamStatsSummary(
    val statsResult: Result<TeamStats?> = Result.Loading(),
    val recentForm: List<Char> = emptyList()
)
