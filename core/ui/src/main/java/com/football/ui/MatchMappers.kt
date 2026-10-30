package com.football.ui

import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toTimeFormat
import com.football.model.Fixtures
import com.football.model.MatchUiModel
import com.football.model.countRedCards
import com.football.model.extractLatestEvent

/**
 * Shared in core:ui (not :feature:matches) because :feature:league and :feature:teams also need
 * it to render their own match lists without depending on the matches feature module directly.
 */
fun Fixtures.Response.toUiModel(): MatchUiModel {
    val homeId = teams?.home?.id ?: 0
    val awayId = teams?.away?.id ?: 0
    val (latestText, latestType) = extractLatestEvent()

    return MatchUiModel(
        id = fixture?.id ?: 0,
        date = fixture?.date.toStringOrEmpty(),
        status = fixture?.status?.long.toStringOrEmpty(),
        statusShort = fixture?.status?.short.toStringOrEmpty(),
        time = fixture?.date?.toTimeFormat().toStringOrEmpty(),
        homeTeamName = teams?.home?.name.toStringOrEmpty(),
        homeTeamLogo = teams?.home?.logo.toStringOrEmpty(),
        homeTeamScore = goals?.home?.toString() ?: "",
        homeTeamId = homeId,
        homeWinner = teams?.home?.winner == true,
        awayTeamName = teams?.away?.name.toStringOrEmpty(),
        awayTeamLogo = teams?.away?.logo.toStringOrEmpty(),
        awayTeamScore = goals?.away?.toString() ?: "",
        awayTeamId = awayId,
        awayWinner = teams?.away?.winner == true,
        homeRedCards = countRedCards(homeId),
        awayRedCards = countRedCards(awayId),
        leagueName = league?.name.toStringOrEmpty(),
        leagueLogo = league?.logo.toStringOrEmpty(),
        originalData = this,
        elapsed = fixture?.status?.elapsed,
        latestEventText = latestText,
        latestEventType = latestType
    )
}
