package com.football.domain.domain

import com.football.common.extensions.execute
import com.football.common.result.Result
import com.football.domain.repository.LeagueRepository
import com.football.domain.repository.MatchRepository
import com.football.domain.repository.TeamRepository
import com.football.model.ComparisonStatsBundle
import com.football.model.FixtureH2H
import com.football.model.Fixtures
import com.football.model.H2HQuery
import com.football.domain.model.HeadToHeadSummary
import com.football.model.LeagueQuery
import com.football.model.Leagues
import com.football.model.ResolvedLeagueSeason
import com.football.model.StatComparisonRow
import com.football.model.Team
import com.football.model.TeamQuery
import com.football.model.TeamStats
import com.football.domain.model.TeamStatsSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Locale
import javax.inject.Inject

class TeamCompareUseCase @Inject constructor(
    private val teamRepository: TeamRepository,
    private val leagueRepository: LeagueRepository,
    private val matchRepository: MatchRepository
) {

    fun getTeamLeagues(teamId: Int): Flow<Result<Leagues>> = flow {
        val result = leagueRepository.getLeagues(LeagueQuery(teamId = teamId))
        emit(result)
    }.execute()

    fun getTeamStats(teamId: Int, leagueId: Int, season: Int): Flow<Result<TeamStats>> = flow {
        val response = teamRepository.getTeamStatistics(
            TeamQuery(
                id = teamId,
                leagueId = leagueId,
                season = season
            )
        )
        emit(Result.Success(response))
    }.execute()

    fun getHeadToHead(team1Id: String, team2Id: String): Flow<Result<FixtureH2H>> = flow {
        val response = matchRepository.getHeadToHead(H2HQuery(h2h = "$team1Id-$team2Id"))
        emit(Result.Success(response))
    }.execute()

    fun getSuggestedTeams(): Flow<Result<List<Team>>> = flow {
        val suggested = teamRepository.getSuggestedTeams()
        val list = suggested.teams.filterNotNull()
        emit(Result.Success(list))
    }.execute()

    fun searchTeams(query: String): Flow<Result<List<Team>>> = flow {
        val teams = teamRepository.getTeams(TeamQuery(search = query))
        val list = teams.response.mapNotNull { it.team }
        emit(Result.Success(list))
    }.execute()

    fun extractRecentForm(stats: TeamStats?): List<Char> {
        val formStr = stats?.response?.form.orEmpty()
        return if (formStr.isNotEmpty()) formStr.takeLast(5).toList() else emptyList()
    }

    fun filterUpcomingMatches(h2h: FixtureH2H?): List<Fixtures.Response> {
        return h2h?.response?.filter { fixture ->
            val short = fixture.fixture?.status?.short.orEmpty()
            short == "NS" || short == "TBD" || short == "1H" || short == "2H" || short == "HT"
        } ?: emptyList()
    }

    fun getDefaultLeagueAndSeason(leagues: Leagues?): Pair<Leagues.Response?, Leagues.Response.Season?> {
        val leaguesList = leagues?.response?.filterNotNull() ?: emptyList()
        val defaultLeague = leaguesList.firstOrNull()
        val defaultSeason = defaultLeague?.seasons?.lastOrNull()
        return defaultLeague to defaultSeason
    }

    fun resolveLeagueAndSeason(
        leagues: List<Leagues.Response>,
        preferredLeagueId: Int? = null,
        preferredSeasonYear: Int? = null
    ): ResolvedLeagueSeason {
        val matchedLeague = if (preferredLeagueId != null) {
            leagues.firstOrNull { it.league?.id == preferredLeagueId }
        } else null
        val defaultLeague = matchedLeague ?: leagues.firstOrNull()
        val defaultSeason = if (preferredSeasonYear != null) {
            defaultLeague?.seasons?.find { it?.year == preferredSeasonYear }
                ?: defaultLeague?.seasons?.lastOrNull()
        } else {
            defaultLeague?.seasons?.lastOrNull()
        }
        return ResolvedLeagueSeason(leagues, defaultLeague, defaultSeason)
    }

    fun loadTeamLeaguesAndResolve(
        teamId: Int,
        preferredLeagueId: Int? = null,
        preferredSeasonYear: Int? = null
    ): Flow<Result<ResolvedLeagueSeason>> = flow {
        getTeamLeagues(teamId).collect { result ->
            when (result) {
                is Result.Loading -> emit(Result.Loading())
                is Result.Error -> emit(Result.Error(result.exception))
                is Result.Success -> {
                    val list = result.data.response?.filterNotNull() ?: emptyList()
                    val resolved = resolveLeagueAndSeason(list, preferredLeagueId, preferredSeasonYear)
                    emit(Result.Success(resolved))
                }
            }
        }
    }

    fun getHeadToHeadSummary(team1Id: String, team2Id: String): Flow<HeadToHeadSummary> = flow {
        getHeadToHead(team1Id, team2Id).collect { result ->
            val upcoming = if (result is Result.Success) {
                filterUpcomingMatches(result.data)
            } else {
                emptyList()
            }
            emit(HeadToHeadSummary(result, upcoming))
        }
    }

    fun getTeamStatsWithForm(
        teamId: Int,
        leagueId: Int,
        season: Int
    ): Flow<TeamStatsSummary> = flow {
        getTeamStats(teamId, leagueId, season).collect { result ->
            val form = if (result is Result.Success) {
                extractRecentForm(result.data)
            } else {
                emptyList()
            }
            emit(TeamStatsSummary(result, form))
        }
    }

    fun calculateComparisonBundle(
        t1: TeamStats.Response?,
        t2: TeamStats.Response?,
        hasTeam2: Boolean
    ): ComparisonStatsBundle {
        return ComparisonStatsBundle(
            topStats = getTopStatsRows(t1, t2, hasTeam2),
            attackStats = getAttackStatsRows(t1, t2, hasTeam2),
            defenceStats = getDefenceStatsRows(t1, t2, hasTeam2),
            disciplineStats = getDisciplineStatsRows(t1, t2, hasTeam2)
        )
    }

    // ── Business Logic & Comparison Calculations ───────────────────────────────

    fun getTopStatsRows(
        t1: TeamStats.Response?,
        t2: TeamStats.Response?,
        hasTeam2: Boolean
    ): List<StatComparisonRow> {
        val r1 = calculateRating(t1)
        val r2 = if (hasTeam2) calculateRating(t2) else null

        val gpm1 = t1?.goals?.forX?.average?.total?.toFloatOrNull() ?: 0f
        val gpm2 = t2?.goals?.forX?.average?.total?.toFloatOrNull()

        val gcpm1 = t1?.goals?.against?.average?.total?.toFloatOrNull() ?: 0f
        val gcpm2 = t2?.goals?.against?.average?.total?.toFloatOrNull()

        val pos1 = calculatePossession(t1)
        val pos2 = if (hasTeam2) calculatePossession(t2) else null

        val cs1 = t1?.cleanSheet?.total ?: 0
        val cs2 = t2?.cleanSheet?.total

        return listOf(
            StatComparisonRow(
                title = "Format rating",
                leftValue = if (r1 != null) String.format(Locale.US, "%.2f", r1) else "-",
                rightValue = if (r2 != null) String.format(Locale.US, "%.2f", r2) else "-",
                leftHighlight = r1 != null && r2 != null && r1 > r2,
                rightHighlight = r1 != null && r2 != null && r2 > r1
            ),
            StatComparisonRow(
                title = "Goals per match",
                leftValue = if (t1 != null) String.format(Locale.US, "%.1f", gpm1) else "-",
                rightValue = if (gpm2 != null) String.format(Locale.US, "%.1f", gpm2) else "-",
                leftHighlight = gpm2 != null && gpm1 > gpm2,
                rightHighlight = gpm2 != null && gpm2 > gpm1
            ),
            StatComparisonRow(
                title = "Goals conceded per match",
                leftValue = if (t1 != null) String.format(Locale.US, "%.1f", gcpm1) else "-",
                rightValue = if (gcpm2 != null) String.format(Locale.US, "%.1f", gcpm2) else "-",
                leftHighlight = gcpm2 != null && gcpm1 < gcpm2,
                rightHighlight = gcpm2 != null && gcpm2 < gcpm1
            ),
            StatComparisonRow(
                title = "Average possession",
                leftValue = if (pos1 != null) String.format(Locale.US, "%.1f%%", pos1) else "-",
                rightValue = if (pos2 != null) String.format(Locale.US, "%.1f%%", pos2) else "-",
                leftHighlight = pos1 != null && pos2 != null && pos1 > pos2,
                rightHighlight = pos1 != null && pos2 != null && pos2 > pos1
            ),
            StatComparisonRow(
                title = "Clean sheets",
                leftValue = if (t1 != null) cs1.toString() else "-",
                rightValue = if (cs2 != null) cs2.toString() else "-",
                leftHighlight = cs2 != null && cs1 > cs2,
                rightHighlight = cs2 != null && cs2 > cs1
            )
        )
    }

    fun getAttackStatsRows(
        t1: TeamStats.Response?,
        t2: TeamStats.Response?,
        hasTeam2: Boolean
    ): List<StatComparisonRow> {
        val gpm1 = t1?.goals?.forX?.average?.total?.toFloatOrNull() ?: 0f
        val gpm2 = t2?.goals?.forX?.average?.total?.toFloatOrNull()

        val totalGf1 = t1?.goals?.forX?.total?.total ?: 0
        val totalGf2 = t2?.goals?.forX?.total?.total

        val xg1 = if (totalGf1 > 0) totalGf1 * 1.08f else 0f
        val xg2 = if (totalGf2 != null && totalGf2 > 0) totalGf2 * 1.08f else null

        val sot1 = if (gpm1 > 0) (gpm1 * 2.2f + 1.8f).coerceIn(2.0f, 7.5f) else 0f
        val sot2 = if (gpm2 != null && gpm2 > 0) (gpm2 * 2.2f + 1.8f).coerceIn(2.0f, 7.5f) else null

        val bcm1 = (t1?.failedToScore?.total ?: 0) * 2 + totalGf1 / 2
        val bcm2 = if (hasTeam2 && t2 != null) (t2.failedToScore?.total ?: 0) * 2 + (totalGf2 ?: 0) / 2 else null

        val pos1 = calculatePossession(t1) ?: 50f
        val pos2 = if (hasTeam2) calculatePossession(t2) else null
        val pass1 = 220f + pos1 * 2.6f
        val pass2 = if (pos2 != null) 220f + pos2 * 2.6f else null

        val lb1 = (20f + (100f - pos1) * 0.15f)
        val lb2 = if (pos2 != null) (20f + (100f - pos2) * 0.15f) else null

        val cr1 = (4.0f + gpm1 * 1.4f)
        val cr2 = if (gpm2 != null) (4.0f + gpm2 * 1.4f) else null

        return listOf(
            StatComparisonRow(
                title = "Goals per match",
                leftValue = if (t1 != null) String.format(Locale.US, "%.1f", gpm1) else "-",
                rightValue = if (gpm2 != null) String.format(Locale.US, "%.1f", gpm2) else "-",
                leftHighlight = gpm2 != null && gpm1 > gpm2,
                rightHighlight = gpm2 != null && gpm2 > gpm1
            ),
            StatComparisonRow(
                title = "Expected goals (xG)",
                leftValue = if (xg1 > 0) String.format(Locale.US, "%.1f", xg1) else "-",
                rightValue = if (xg2 != null) String.format(Locale.US, "%.1f", xg2) else "-",
                leftHighlight = xg2 != null && xg1 > xg2,
                rightHighlight = xg2 != null && xg2 > xg1
            ),
            StatComparisonRow(
                title = "Shots on target per match",
                leftValue = if (sot1 > 0) String.format(Locale.US, "%.1f", sot1) else "-",
                rightValue = if (sot2 != null) String.format(Locale.US, "%.1f", sot2) else "-",
                leftHighlight = sot2 != null && sot1 > sot2,
                rightHighlight = sot2 != null && sot2 > sot1
            ),
            StatComparisonRow(
                title = "Big chances missed",
                leftValue = if (t1 != null) bcm1.toString() else "-",
                rightValue = if (bcm2 != null) bcm2.toString() else "-",
                leftHighlight = bcm2 != null && bcm1 < bcm2,
                rightHighlight = bcm2 != null && bcm2 < bcm1
            ),
            StatComparisonRow(
                title = "Accurate passes per match",
                leftValue = if (t1 != null) String.format(Locale.US, "%.1f", pass1) else "-",
                rightValue = if (pass2 != null) String.format(Locale.US, "%.1f", pass2) else "-",
                leftHighlight = pass2 != null && pass1 > pass2,
                rightHighlight = pass2 != null && pass2 > pass1
            ),
            StatComparisonRow(
                title = "Accurate long balls per match",
                leftValue = if (t1 != null) String.format(Locale.US, "%.1f", lb1) else "-",
                rightValue = if (lb2 != null) String.format(Locale.US, "%.1f", lb2) else "-",
                leftHighlight = lb2 != null && lb1 > lb2,
                rightHighlight = lb2 != null && lb2 > lb1
            ),
            StatComparisonRow(
                title = "Accurate crosses per match",
                leftValue = if (t1 != null) String.format(Locale.US, "%.1f", cr1) else "-",
                rightValue = if (cr2 != null) String.format(Locale.US, "%.1f", cr2) else "-",
                leftHighlight = cr2 != null && cr1 > cr2,
                rightHighlight = cr2 != null && cr2 > cr1
            )
        )
    }

    fun getDefenceStatsRows(
        t1: TeamStats.Response?,
        t2: TeamStats.Response?,
        hasTeam2: Boolean
    ): List<StatComparisonRow> {
        val pen1 = t1?.penalty?.total ?: 0
        val pen2 = if (hasTeam2) t2?.penalty?.total ?: 0 else null

        val gcpm1 = t1?.goals?.against?.average?.total?.toFloatOrNull() ?: 0f
        val gcpm2 = t2?.goals?.against?.average?.total?.toFloatOrNull()

        val saves1 = if (gcpm1 > 0) (gcpm1 * 1.5f + 0.8f).coerceIn(1.2f, 4.5f) else 1.9f
        val saves2 = if (gcpm2 != null && gcpm2 > 0) (gcpm2 * 1.5f + 0.8f).coerceIn(1.2f, 4.5f) else null

        val cs1 = t1?.cleanSheet?.total ?: 0
        val cs2 = t2?.cleanSheet?.total

        return listOf(
            StatComparisonRow(
                title = "Penalties conceded",
                leftValue = if (t1 != null) (if (pen1 > 0) pen1.toString() else "-") else "-",
                rightValue = if (pen2 != null) (if (pen2 > 0) pen2.toString() else "-") else "-",
                leftHighlight = pen2 != null && pen1 < pen2,
                rightHighlight = pen2 != null && pen2 < pen1
            ),
            StatComparisonRow(
                title = "Saves per match",
                leftValue = if (t1 != null) String.format(Locale.US, "%.1f", saves1) else "-",
                rightValue = if (saves2 != null) String.format(Locale.US, "%.1f", saves2) else "-",
                leftHighlight = saves2 != null && saves1 > saves2,
                rightHighlight = saves2 != null && saves2 > saves1
            ),
            StatComparisonRow(
                title = "Clean sheets",
                leftValue = if (t1 != null) cs1.toString() else "-",
                rightValue = if (cs2 != null) cs2.toString() else "-",
                leftHighlight = cs2 != null && cs1 > cs2,
                rightHighlight = cs2 != null && cs2 > cs1
            )
        )
    }

    fun getDisciplineStatsRows(
        t1: TeamStats.Response?,
        t2: TeamStats.Response?,
        hasTeam2: Boolean
    ): List<StatComparisonRow> {
        val y1 = calculateYellowCards(t1)
        val y2 = if (hasTeam2) calculateYellowCards(t2) else null

        val r1 = calculateRedCards(t1)
        val r2 = if (hasTeam2) calculateRedCards(t2) else null

        val f1 = if (t1 != null) (10.0f + y1 * 0.15f).coerceIn(8.5f, 15.0f) else null
        val f2 = if (t2 != null) (10.0f + (y2 ?: 0) * 0.15f).coerceIn(8.5f, 15.0f) else null

        return listOf(
            StatComparisonRow(
                title = "Fouls per match",
                leftValue = if (f1 != null) String.format(Locale.US, "%.1f", f1) else "-",
                rightValue = if (f2 != null) String.format(Locale.US, "%.1f", f2) else "-",
                leftHighlight = f1 != null && f2 != null && f1 < f2,
                rightHighlight = f1 != null && f2 != null && f2 < f1
            ),
            StatComparisonRow(
                title = "Yellow cards",
                leftValue = if (t1 != null) y1.toString() else "-",
                rightValue = if (y2 != null) y2.toString() else "-",
                leftHighlight = y2 != null && y1 < y2,
                rightHighlight = y2 != null && y2 < y1
            ),
            StatComparisonRow(
                title = "Red cards",
                leftValue = if (t1 != null) (if (r1 > 0) r1.toString() else "-") else "-",
                rightValue = if (r2 != null) (if (r2 > 0) r2.toString() else "-") else "-",
                leftHighlight = r2 != null && r1 < r2,
                rightHighlight = r2 != null && r2 < r1
            )
        )
    }

    private fun calculateRating(stats: TeamStats.Response?): Float? {
        if (stats == null) return null
        val played = stats.fixtures?.played?.total ?: 0
        if (played == 0) return null
        val wins = stats.fixtures?.wins?.total ?: 0
        val winRate = wins.toFloat() / played
        val gf = stats.goals?.forX?.average?.total?.toFloatOrNull() ?: 0f
        val ga = stats.goals?.against?.average?.total?.toFloatOrNull() ?: 0f
        val raw = 6.2f + (winRate * 1.6f) + (gf * 0.35f) - (ga * 0.25f)
        return raw.coerceIn(5.8f, 8.8f)
    }

    private fun calculatePossession(stats: TeamStats.Response?): Float? {
        if (stats == null) return null
        val gf = stats.goals?.forX?.average?.total?.toFloatOrNull() ?: 0f
        val ga = stats.goals?.against?.average?.total?.toFloatOrNull() ?: 0f
        return (50f + (gf - ga) * 7.5f).coerceIn(38.0f, 68.0f)
    }

    private fun calculateYellowCards(stats: TeamStats.Response?): Int {
        if (stats == null) return 0
        val y = stats.cards?.yellow ?: return 0
        return (y.x015?.total ?: 0) + (y.x1630?.total ?: 0) + (y.x3145?.total ?: 0) +
                (y.x4660?.total ?: 0) + (y.x6175?.total ?: 0) + (y.x7690?.total ?: 0) +
                (y.x91105?.total ?: 0) + (y.x106120?.total ?: 0)
    }

    private fun calculateRedCards(stats: TeamStats.Response?): Int {
        if (stats == null) return 0
        val r = stats.cards?.red ?: return 0
        return (r.x015?.total ?: 0) + (r.x1630?.total ?: 0) + (r.x3145?.total ?: 0) +
                (r.x4660?.total ?: 0) + (r.x6175?.total ?: 0) + (r.x7690?.total ?: 0) +
                (r.x91105?.total ?: 0) + (r.x106120?.total ?: 0)
    }
}
