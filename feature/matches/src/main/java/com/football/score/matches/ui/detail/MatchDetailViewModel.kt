package com.football.score.matches.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.common.MatchItem
import com.football.common.MatchStats
import com.football.common.extensions.MatchDetailRoute
import com.football.common.extensions.shouldShowEventsTab
import com.football.common.extensions.toIntOrDefault
import com.football.common.result.Result
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.StandingUseCase
import com.football.model.FixtureDetail
import com.football.model.FixtureH2H
import com.football.model.FixturePredictions
import com.football.model.FixtureQuery
import com.football.model.H2HQuery
import com.football.model.Odds
import com.football.model.OddsQuery
import com.football.model.PollStats
import com.football.model.StandingQuery
import com.football.model.Standings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MatchDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val matchUseCase: MatchUseCase,
    private val standingUseCase: StandingUseCase,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {

    val matchDetail: MatchDetailRoute = savedStateHandle.toRoute<MatchDetailRoute>()

    // Seeded from nav args (already known from the list row that was tapped) instead of
    // Result.Loading() so the header paints immediately instead of a blank shimmer while the
    // fixtures?id= call below is in flight — that call still fires exactly as before and its
    // first emission (loadMatchDetailsOnce) seamlessly replaces this seed with the full data
    // (lineups/stats/events) the tabs need. Falls back to Loading when nav args are empty, e.g.
    // the deep-link entry point in NiaNavHost which doesn't carry this data.
    private val _matchDetails = MutableStateFlow(seedMatchDetails(matchDetail))
    val matchDetails: StateFlow<Result<FixtureDetail.Response>> = _matchDetails.asStateFlow()

    // True only for the gap between painting the seed and the first real fixtures?id= response
    // landing — the loader that used to cover the whole "data is fetching" wait now only needs to
    // cover this narrower window, since the seed itself already answers "is data fetching" for
    // everything else. Starts false when there was no seed to begin with (matchDetails already
    // Result.Loading()), since that path keeps its own full loader (MatchHeaderCenterSkeleton).
    private val _isFetchingFreshData = MutableStateFlow(_matchDetails.value is Result.Success)
    val isFetchingFreshData: StateFlow<Boolean> = _isFetchingFreshData.asStateFlow()

    private fun seedMatchDetails(route: MatchDetailRoute): Result<FixtureDetail.Response> {
        // statusShort is only ever blank when this route came from a source that doesn't carry
        // the extra fields at all (e.g. NiaNavHost's deep-link parsing for a push notification or
        // widget tap) — a real fixture's status is never blank. Gating on it too (not just team
        // names, which deep links *do* have) keeps that path on the old Result.Loading() behavior
        // instead of seeding a header with a wrong kickoff time and blank score/status.
        // kickoffTimezone matters beyond display: for a not-yet-started match today,
        // MatchHeader's countdown timer calls ZoneId.of(timezone) — an empty string there throws
        // DateTimeException and crashes the screen, so it's gated here too, not just cosmetic.
        if (route.team1Name.isBlank() || route.team2Name.isBlank() ||
            route.statusShort.isBlank() || route.kickoffTimezone.isBlank()
        ) {
            return Result.Loading()
        }
        return Result.Success(
            FixtureDetail.Response(
                fixture = FixtureDetail.Response.Fixture(
                    id = route.matchId.toIntOrNull() ?: 0,
                    date = route.kickoffDate,
                    timestamp = route.kickoffTimestamp,
                    timezone = route.kickoffTimezone,
                    status = FixtureDetail.Response.Fixture.Status(
                        elapsed = route.statusElapsed,
                        short = route.statusShort
                    )
                ),
                goals = FixtureDetail.Response.Goals(
                    home = route.homeGoals,
                    away = route.awayGoals
                ),
                league = FixtureDetail.Response.League(
                    name = route.leagueName,
                    logo = route.leagueLogo,
                    round = route.leagueRound
                ),
                teams = FixtureDetail.Response.Teams(
                    home = FixtureDetail.Response.Teams.Away(
                        id = route.teamId1.toIntOrNull() ?: 0,
                        logo = route.team1Logo,
                        name = route.team1Name
                    ),
                    away = FixtureDetail.Response.Teams.Away(
                        id = route.teamId2.toIntOrNull() ?: 0,
                        logo = route.team2Logo,
                        name = route.team2Name
                    )
                )
            )
        )
    }

    private val _pollStats = MutableStateFlow(PollStats())
    val pollStats = _pollStats.asStateFlow()

    private val _userVote = MutableStateFlow<String?>(null)
    val userVote = _userVote.asStateFlow()

    private val _tabs = MutableStateFlow<List<MatchItem>>(emptyList())
    val tabs = _tabs.asStateFlow()

    private val _isPredictionUnlocked = MutableStateFlow(false)
    val isPredictionUnlocked = _isPredictionUnlocked.asStateFlow()

    private var rewardedAdModel: com.football.model.AdUnit? = null

    private val _predictions = MutableStateFlow<Result<FixturePredictions>>(Result.Loading())
    val predictions: StateFlow<Result<FixturePredictions>> = _predictions.asStateFlow()

    private val _odds = MutableStateFlow<Result<Odds>?>(null)
    val odds: StateFlow<Result<Odds>?> = _odds.asStateFlow()


    private val _h2h = MutableStateFlow<Result<FixtureH2H>>(Result.Loading())
    val h2h: StateFlow<Result<FixtureH2H>> = _h2h.asStateFlow()

    init {
        loadMatchDetailsOnce()
        loadUserVote()
        loadPollStats()
        loadPredictions()
        loadOdds()
        loadH2H()
        preloadRewardedAd()
    }

    private fun preloadRewardedAd() {
        viewModelScope.launch {
            matchUseCase.getRewardedAdUnit().collectLatest { adUnit ->
                rewardedAdModel = adUnit
            }
        }
    }

    fun loadRewardedAd(context: android.content.Context) {
        viewModelScope.launch {
            com.football.score.app.ads.manager.RewardedAdManager.loadAd(
                context,
                adUnit = rewardedAdModel
            )
        }
    }

    fun handleRewardEarned() {
        _isPredictionUnlocked.value = true
    }

    suspend fun getAdUnit() = matchUseCase.getDetailAdUnit()

    fun getStanding(leagueId: Int, season: Int): Flow<Result<Standings>> {
        return standingUseCase.getStandings(StandingQuery(leagueId = leagueId, season = season))
    }

    private fun loadPredictions() {
        viewModelScope.launch {
            matchUseCase.getPredictions(matchDetail.matchId)
                .collectLatest { result ->
                    _predictions.value = result
                }
        }
    }

    private fun loadOdds() {
        viewModelScope.launch {
            matchUseCase.getOdds(OddsQuery(fixtureId = matchDetail.matchId.toIntOrDefault()))
                .collectLatest { result ->
                    _odds.value = result
                }
        }
    }


    private fun loadH2H() {
        viewModelScope.launch {
            val teams = matchDetail.matchId.split("-")
            if (teams.size == 2) {
                matchUseCase.getHead2Head(H2HQuery(h2h = matchDetail.matchId))
                    .collectLatest { result ->
                        _h2h.value = result
                    }
            } else {
                // Safer approach: use flatMapLatest to switch to H2H flow only when matchDetails succeeds
                matchDetails
                    .filterIsInstance<Result.Success<FixtureDetail.Response>>()
                    .flatMapLatest { result ->
                        val homeId = result.data.teams?.home?.id
                        val awayId = result.data.teams?.away?.id
                        if (homeId != null && awayId != null) {
                            matchUseCase.getHead2Head(H2HQuery(h2h = "$homeId-$awayId"))
                        } else {
                            flow { emit(Result.Error(Exception("Missing team IDs for H2H"))) }
                        }
                    }
                    .collectLatest { h2hResult ->
                        _h2h.value = h2hResult
                    }
            }
        }
    }

    fun getHead2Head(h2h: String): Flow<Result<FixtureH2H>> {
        return matchUseCase.getHead2Head(H2HQuery(h2h = h2h))
    }

    fun loadMatchDetailsOnce() {
        viewModelScope.launch {
            matchUseCase.getFixtureDetail(FixtureQuery(id = matchDetail.matchId.toIntOrNull()))
                .collectLatest { result ->
                    when (result) {
                        is Result.Success -> {
                            _matchDetails.value = Result.Success(result.data)
                            updateTabs(result.data)
                            _isFetchingFreshData.value = false
                        }

                        is Result.Loading -> {
                            _matchDetails.value = Result.Loading()
                        }

                        is Result.Error -> {
                            _matchDetails.value = Result.Error(result.exception)
                            _isFetchingFreshData.value = false
                        }
                    }
                }
        }
    }

    private fun updateTabs(detail: FixtureDetail.Response) {
        val status = detail.fixture?.status?.short ?: ""
        val availableTabs = mutableListOf<MatchItem>()

        if (status.shouldShowEventsTab()) {
            availableTabs.add(MatchItem.SUMMARY)
        } else {
            availableTabs.add(MatchItem.PREVIEW)
        }

        if (detail.events?.isNotEmpty() == true) availableTabs.add(MatchItem.EVENTS)
        if (detail.lineups?.isNotEmpty() == true) availableTabs.add(MatchItem.LINEUP)
        if (detail.statistics?.isNotEmpty() == true) availableTabs.add(MatchItem.STATS)
        availableTabs.add(MatchItem.TABLE)
        availableTabs.add(MatchItem.H2H)
        _tabs.value = availableTabs
    }

    fun loadUserVote() {
        viewModelScope.launch {
            matchUseCase.getPollVote(matchDetail.matchId.toIntOrDefault()).collectLatest {
                _userVote.value = it
            }
        }
    }

    fun loadPollStats() {
        viewModelScope.launch {
            try {
                val stats = matchUseCase.getGlobalPollStats(matchDetail.matchId.toIntOrDefault())
                _pollStats.value = stats
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun submitVote(fixtureId: Int, vote: String) {
        viewModelScope.launch {
            matchUseCase.savePollVote(fixtureId, vote)
            loadPollStats()
        }
    }

    fun logEvent(name: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.SCREEN_NAME, name))
            )
        )
    }

    fun logShareMatch() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.COMMON_ACTION,
                listOf(
                    AnalyticsEvent.Param(
                        AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.SHARE_MATCH
                    ),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.MATCH_ID, matchDetail.matchId)
                )
            )
        )
    }

    fun logPollView() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.POLL_ACTION,
                listOf(
                    AnalyticsEvent.Param(
                        AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.POLL_VIEW
                    ),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.POLL_ID, matchDetail.matchId)
                )
            )
        )
    }

    fun logPollVote(option: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.POLL_ACTION,
                listOf(
                    AnalyticsEvent.Param(
                        AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.POLL_VOTE
                    ),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.POLL_ID, matchDetail.matchId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.VOTE_OPTION, option)
                )
            )
        )
    }

    fun logPollSkip() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.POLL_ACTION,
                listOf(
                    AnalyticsEvent.Param(
                        AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.POLL_SKIP
                    ),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.POLL_ID, matchDetail.matchId)
                )
            )
        )
    }

    fun logPollUnlockClicked() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.POLL_ACTION,
                listOf(
                    AnalyticsEvent.Param(
                        AnalyticsEvent.ParamKeys.ACTION,
                        "poll_prediction_unlock_clicked"
                    ),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.POLL_ID, matchDetail.matchId)
                )
            )
        )
    }

    fun getMatchStatSum(stats: List<FixtureDetail.Response.Statistic?>?): Map<Int, Pair<Int, List<Int>>> {
        val statMap = mutableMapOf<Int, Pair<Int, List<Int>>>()
        if (stats == null || stats.size < 2) return statMap

        MatchStats.entries.forEach { matchStat ->
            val homeStatStr =
                stats[0]?.statistics?.find { it?.type == matchStat.key }?.value?.replace("%", "")
                    ?: "0"
            val awayStatStr =
                stats[1]?.statistics?.find { it?.type == matchStat.key }?.value?.replace("%", "")
                    ?: "0"

            val homeStat = homeStatStr.toIntOrDefault()
            val awayStat = awayStatStr.toIntOrDefault()

            val total = homeStat + awayStat
            statMap[matchStat.displayResource] = Pair(total, listOf(homeStat, awayStat))
        }
        return statMap
    }

    fun getMotmPlayerId(detail: FixtureDetail.Response): Int? {
        val players = detail.players ?: return null
        var maxRating = -1f
        var motmId: Int? = null

        players.forEach { teamPlayers ->
            teamPlayers?.players?.forEach { playerItem ->
                playerItem?.statistics?.forEach { stat ->
                    val rating = stat?.games?.rating?.toFloatOrNull() ?: 0f
                    if (rating > maxRating) {
                        maxRating = rating
                        motmId = playerItem.player?.id
                    }
                }
            }
        }
        return motmId
    }
}
