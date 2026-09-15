package com.football.ui

import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toTimeFormat
import com.football.model.Fixtures
import com.football.model.MatchUiModel

/**
 * Shared in core:ui (not :feature:matches) because :feature:league and :feature:teams also need
 * it to render their own match lists without depending on the matches feature module directly.
 */
fun Fixtures.Response.toUiModel(): MatchUiModel {
    return MatchUiModel(
        id = fixture?.id ?: 0,
        date = fixture?.date.toStringOrEmpty(),
        status = fixture?.status?.long.toStringOrEmpty(),
        statusShort = fixture?.status?.short.toStringOrEmpty(),
        time = fixture?.date?.toTimeFormat().toStringOrEmpty(),
        homeTeamName = teams?.home?.name.toStringOrEmpty(),
        homeTeamLogo = teams?.home?.logo.toStringOrEmpty(),
        homeTeamScore = goals?.home?.toString() ?: "",
        homeTeamId = teams?.home?.id ?: 0,
        homeWinner = teams?.home?.winner == true,
        awayTeamName = teams?.away?.name.toStringOrEmpty(),
        awayTeamLogo = teams?.away?.logo.toStringOrEmpty(),
        awayTeamScore = goals?.away?.toString() ?: "",
        awayTeamId = teams?.away?.id ?: 0,
        awayWinner = teams?.away?.winner == true,
        homeRedCards = 0,
        awayRedCards = 0,
        leagueName = league?.name.toStringOrEmpty(),
        leagueLogo = league?.logo.toStringOrEmpty(),
        originalData = this
    )
}
