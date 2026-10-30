package com.football.model

import kotlinx.serialization.Serializable

@Serializable
data class MatchUiModel(
    val id: Int,
    val date: String,
    val status: String,
    val statusShort: String,
    val time: String,
    val homeTeamName: String,
    val homeTeamLogo: String,
    val homeTeamScore: String,
    val homeTeamId: Int,
    val homeWinner: Boolean,
    val awayTeamName: String,
    val awayTeamLogo: String,
    val awayTeamScore: String,
    val awayTeamId: Int,
    val awayWinner: Boolean,
    val homeRedCards: Int = 0,
    val awayRedCards: Int = 0,
    val leagueName: String,
    val leagueLogo: String,
    val originalData: Fixtures.Response,
    val elapsed: Int? = null,
    val latestEventText: String? = null,
    val latestEventType: String? = null
) : ListItem
