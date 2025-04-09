package com.football.model

data class TopPlayerStats(
    val player: Player?,
    val itemCount: Int? = null,
    val team: PlayerStatistics.Response.Statistic.Team?
)