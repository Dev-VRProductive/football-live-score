package com.football.score.matches.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.common.MatchItem
import com.football.common.result.Result
import com.football.common.extensions.toIntOrDefault
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.StandingUseCase
import com.football.model.FixtureDetail
import com.football.model.FixtureQuery
import com.football.model.StandingQuery
import com.football.model.Standings
import com.football.model.Odds
import com.football.model.OddsQuery
import com.football.common.MatchStats
import com.football.score.database.model.MatchPoll
import com.football.common.extensions.MatchDetailRoute
import androidx.navigation.toRoute
import com.football.model.FixturePredictions
import com.football.model.FixtureH2H
import com.football.model.H2HQuery
import com.football.model.Injuries
import com.football.model.PollStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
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

    private val _matchDetails = MutableStateFlow<Result<FixtureDetail.Response>>(Result.Loading())
    val matchDetails: StateFlow<Result<FixtureDetail.Response>> = _matchDetails.asStateFlow()

    private val _pollStats = MutableStateFlow(PollStats())
    val pollStats = _pollStats.asStateFlow()

    private val _userVote = MutableStateFlow<MatchPoll?>(null)
    val userVote = _userVote.asStateFlow()

    private val _showAppWidgetBottomSheet = MutableStateFlow(false)
    val showAppWidgetBottomsheet = _showAppWidgetBottomSheet.asStateFlow()

    private val _tabs = MutableStateFlow<List<MatchItem>>(emptyList())
    val tabs = _tabs.asStateFlow()

    private val _predictions = MutableStateFlow<Result<FixturePredictions>>(Result.Loading())
    val predictions: StateFlow<Result<FixturePredictions>> = _predictions.asStateFlow()

    private val _odds = MutableStateFlow<Result<Odds>?>(null)
    val odds: StateFlow<Result<Odds>?> = _odds.asStateFlow()

    private val _injuries = MutableStateFlow<Result<Injuries>>(Result.Loading())
    val injuries: StateFlow<Result<Injuries>> = _injuries.asStateFlow()

    init {
        loadMatchDetailsOnce()
        loadUserVote()
        loadPollStats()
        loadPredictions()
        loadOdds()
        loadInjuries()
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
                    _odds.value = result as Result<Odds>
                }
        }
    }

    fun getOdds(fixtureId: String): Flow<Result<Odds>> {
        return matchUseCase.getOdds(OddsQuery(fixtureId = fixtureId.toIntOrDefault()))
    }

    fun getHead2Head(h2h: String): Flow<Result<FixtureH2H>> {
        return matchUseCase.getHead2Head(H2HQuery(h2h = h2h))
    }

    private fun loadInjuries() {
        viewModelScope.launch {
            matchUseCase.getInjuries(FixtureQuery(id = matchDetail.matchId.toIntOrNull()))
                .collectLatest { result ->
                    _injuries.value = result
                }
        }
    }

    fun loadMatchDetailsOnce() {
        viewModelScope.launch {
            matchUseCase.getFixtureDetail(FixtureQuery(id = matchDetail.matchId.toIntOrNull()))
                .collectLatest { result ->
                    when (result) {
                        is Result.Success -> {
                            _matchDetails.value = Result.Success(result.data)
                            updateTabs(result.data)
                        }
                        is Result.Loading -> {
                            _matchDetails.value = Result.Loading()
                        }
                        is Result.Error -> {
                            _matchDetails.value = Result.Error(result.exception)
                        }
                    }
                }
        }
    }

    private fun updateTabs(detail: FixtureDetail.Response) {
        val availableTabs = mutableListOf(MatchItem.SUMMARY)
        if (detail.events?.isNotEmpty() == true) availableTabs.add(MatchItem.EVENTS)
        if (detail.lineups?.isNotEmpty() == true) availableTabs.add(MatchItem.LINEUP)
        availableTabs.add(MatchItem.PREVIEW)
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

    fun showBottomSheet() {
        _showAppWidgetBottomSheet.value = true
    }

    fun hideBottomSheet() {
        _showAppWidgetBottomSheet.value = false
    }

    fun logEvent(name: String) {
        analyticsHelper.logEvent(AnalyticsEvent(AnalyticsEvent.Types.SCREEN_VIEW, listOf(AnalyticsEvent.Param("tab_name", name))))
    }

    fun getMatchStatSum(stats: List<FixtureDetail.Response.Statistic?>?): Map<Int, Pair<Int, List<Int>>> {
        val statMap = mutableMapOf<Int, Pair<Int, List<Int>>>()
        if (stats == null || stats.size < 2) return statMap

        MatchStats.entries.forEach { matchStat ->
            val homeStatStr = stats[0]?.statistics?.find { it?.type == matchStat.key }?.value?.replace("%", "") ?: "0"
            val awayStatStr = stats[1]?.statistics?.find { it?.type == matchStat.key }?.value?.replace("%", "") ?: "0"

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
