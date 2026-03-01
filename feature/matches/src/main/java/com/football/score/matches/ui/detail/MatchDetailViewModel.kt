package com.football.score.matches.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.MatchItem
import com.football.common.extensions.MatchDetailRoute
import com.football.common.extensions.shouldNotPollFixture
import com.football.common.result.Result
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.StandingUseCase
import com.football.model.FixtureDetail
import com.football.model.FixtureQuery
import com.football.model.H2HQuery
import com.football.model.Odds
import com.football.model.OddsQuery
import com.football.model.StandingQuery
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class MatchDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val matchUseCase: MatchUseCase,
    private val standingUseCase: StandingUseCase,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {


    private var pollingJob: Job? = null

    private var _matchDetail: MutableStateFlow<Result<FixtureDetail.Response>> =
        MutableStateFlow(Result.Loading())
    val matchDetails: StateFlow<Result<FixtureDetail.Response>> get() = _matchDetail.asStateFlow()

    private var _odds: MutableStateFlow<Result<Odds>> = MutableStateFlow(Result.Loading())
    val odds: StateFlow<Result<Odds>> get() = _odds.asStateFlow()

    private var _injuries: MutableStateFlow<Result<com.football.model.Injuries>> =
        MutableStateFlow(Result.Loading())
    val injuries: StateFlow<Result<com.football.model.Injuries>> get() = _injuries.asStateFlow()

    private var _tabs: MutableStateFlow<List<MatchItem>> = MutableStateFlow(arrayListOf())
    val tabs: StateFlow<List<MatchItem>> get() = _tabs.asStateFlow()
    val matchDetail = savedStateHandle.toRoute<MatchDetailRoute>()

    private var _showAppWidgetBottomSheet: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val showAppWidgetBottomsheet get() = _showAppWidgetBottomSheet
    fun loadMatchDetails(fixtureId: String) {
        // Ensure no duplicate jobs
        if (pollingJob == null || pollingJob?.isActive == false) {
            loadInjuries(fixtureId)
            pollingJob = viewModelScope.launch(Dispatchers.IO) {
                matchUseCase.getFixtureDetail(
                        FixtureQuery(
                            id = fixtureId.toIntOrNull(),
                            timezone = ZoneId.systemDefault().toString()
                        )
                ).collectLatest {
                    when (it) {
                        is Result.Error -> {
                            _matchDetail.emit(it)
                        }

                        is Result.Loading -> {

                        }

                        is Result.Success -> {
                            val statusShort = it.data.fixture?.status?.short
                            loadOdds(fixtureId, statusShort)
                            
                            _tabs.emit(matchUseCase.getTabsToBeActive(it.data))
                            _matchDetail.emit(it)
                            if (statusShort?.shouldNotPollFixture() == true) {
                                stopPolling()
                            }
                        }
                    }
                }
            }
        }
    }

    fun showBottomSheet(){
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.COMMON_ACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.APP_WIDGET
                    )
                )
            )
        )
        viewModelScope.launch {
            _showAppWidgetBottomSheet.emit(true)
        }
    }

    fun hideBottomSheet(){
        viewModelScope.launch {
            _showAppWidgetBottomSheet.emit(false)
        }
    }

    fun logEvent(screenName: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(
                    AnalyticsEvent.Param(
                        key = SCREEN_NAME,
                        "matches|${matchDetail.matchId}|${screenName.lowercase()}|${matchDetail.team1Name} VS ${matchDetail.team2Name}"
                    )
                )
            )
        )
    }

    fun logSharePrediction() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.COMMON_ACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.SHARE_PREDICTION
                    )
                )
            )
        )
    }

    // Stop polling API
    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    private fun loadOdds(fixtureId: String, status: String?) {
        val id = fixtureId.toIntOrNull() ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val isLive = status in listOf("1H", "2H", "HT", "ET", "BT", "P", "SUSP", "INT", "LIVE")
            val oddsQuery = OddsQuery(fixtureId = id)
            
            val flow = if (isLive) {
                matchUseCase.getOddsLive(oddsQuery)
            } else {
                matchUseCase.getOdds(oddsQuery)
            }
            
            flow.collectLatest {
                _odds.emit(it)
            }
        }
    }

    private fun loadInjuries(fixtureId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            matchUseCase.getInjuries(
                FixtureQuery(
                    id = fixtureId.toIntOrNull()
                )
            ).collectLatest {
                _injuries.emit(it)
            }
        }
    }

    suspend fun getH2HAdUnit() = matchUseCase.getH2hUnit()

    fun loadMatchDetailsOnce(fixtureId: String) {
        loadInjuries(fixtureId)
        viewModelScope.launch(Dispatchers.IO) {
            matchUseCase.getFixtureDetailOnce(
                FixtureQuery(
                    id = fixtureId.toIntOrNull()
                )
            ).collectLatest {
                if (it is Result.Success) {
                    val statusShort = it.data.fixture?.status?.short
                    loadOdds(fixtureId, statusShort)
                }
                _matchDetail.emit(it)
            }
        }
    }

    fun getTeam1() = matchUseCase.getTeam1Id()
    fun getMatchStatSum(stats: List<FixtureDetail.Response.Statistic?>?) =
        matchUseCase.getMatchStatSum(stats)

    fun getMotmPlayerId(fixture: FixtureDetail.Response): Int? {
        val allPlayers = fixture.players?.flatMap { it?.players ?: emptyList() } ?: emptyList()
        return allPlayers
            .filter { it?.statistics?.firstOrNull()?.games?.rating != null }
            .maxByOrNull { it?.statistics?.firstOrNull()?.games?.rating?.toDoubleOrNull() ?: 0.0 }
            ?.player?.id
    }

    fun getHead2Head(h2h: String) =
        matchUseCase.getHead2Head(
            H2HQuery(
                h2h = h2h,
                timezone = ZoneId.systemDefault().toString()
            )
        )

    fun getOdds(fixtureId: String) = matchUseCase.getOdds(
        OddsQuery(
            fixtureId = fixtureId.toInt()
        )
    )

    fun getPredictions(fixtureId: String) = matchUseCase.getPredictions(fixtureId)

    fun getStanding(league: Int, season: Int) = standingUseCase.getStandings(
        StandingQuery(
            leagueId = league,
            season = season
        )
    )


    suspend fun getAdUnit() = matchUseCase.getDetailAdUnit()
}