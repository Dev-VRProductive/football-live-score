package com.football.model

import com.google.gson.annotations.SerializedName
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
    val leagueName: String,
    val leagueLogo: String,
    val originalData: Fixtures.Response
) : ListItem
