package com.football.score.matches.ui.detail

import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import com.football.model.alerts.AlertSelection
import com.football.model.alerts.AlertPresets
import com.football.model.alerts.AlertKind
import com.football.model.alerts.AlertEntity
import com.football.domain.domain.AlertPreferenceUseCase
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.analytics.AnalyticsManager
import com.football.common.MatchItem
import com.football.common.extensions.MatchDetailRoute
import com.football.common.extensions.liveMatchesShortTags
import com.football.common.extensions.recordException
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
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface MatchDetailUiIntent {
    data object RefreshDetails : MatchDetailUiIntent
    data class SubmitVote(val fixtureId: Int, val vote: String) : MatchDetailUiIntent
    data object RewardEarned : MatchDetailUiIntent
    data class LogScreen(val name: String) : MatchDetailUiIntent
    data object LogShareMatch : MatchDetailUiIntent
    data object LogPollView : MatchDetailUiIntent
    data class LogPollVote(val option: String) : MatchDetailUiIntent
    data object LogPollSkip : MatchDetailUiIntent
    data object LogPollUnlockClicked : MatchDetailUiIntent
    data class LogPollShare(val option: String) : MatchDetailUiIntent
    data class LogMatchTabSwitched(val fromTab: String, val toTab: String) : MatchDetailUiIntent
    data class LogXgStatsViewed(val xgHome: Double, val xgAway: Double) : MatchDetailUiIntent
    data class LogShotMapInteracted(val playerName: String, val shotResult: String, val xgValue: Double) : MatchDetailUiIntent
    data class LogPlayerRatingClicked(val playerId: String, val playerName: String, val rating: String) : MatchDetailUiIntent
    data class LogFixtureCardClicked(val fixture: com.football.model.Fixtures.Response, val sourceScreen: String = "h2h") : MatchDetailUiIntent
    data class LogPollViewed(val pollId: String, val pollQuestion: String, val fixtureId: String) : MatchDetailUiIntent
    data class LogPollOptionVoted(val pollId: String, val fixtureId: String, val selectedOptionId: String) : MatchDetailUiIntent
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class MatchDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val matchUseCase: MatchUseCase,
    private val standingUseCase: StandingUseCase,
    private val alertPreferenceUseCase: AlertPreferenceUseCase,
    private val analyticsHelper: AnalyticsHelper,
    private val analyticsManager: AnalyticsManager = AnalyticsManager(analyticsHelper)
) : ViewModel() {

    private val errorHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "MatchDetailViewModel coroutine error")
        throwable.recordException()
    }

    val matchDetail: MatchDetailRoute = savedStateHandle.toRoute<MatchDetailRoute>()

    // Seeded from nav args via MatchUseCase domain calculation
    private val _matchDetails = MutableStateFlow(matchUseCase.seedMatchDetails(matchDetail))
    val matchDetails: StateFlow<Result<FixtureDetail.Response>> = _matchDetails.asStateFlow()

    // Match alerts: following this match with the bell, and the alert sheet
    val alertSelection: StateFlow<AlertSelection?> = alertPreferenceUseCase
        .observeSelection(AlertEntity.MATCH, matchDetail.matchId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun followMatchAlerts() = viewModelScope.launch(errorHandler) {
        val kickoffMillis = (_matchDetails.value as? Result.Success)?.data?.fixture?.timestamp
            ?.takeIf { it > 0 }?.times(1000) ?: System.currentTimeMillis()
        alertPreferenceUseCase.followMatch(matchDetail.matchId, kickoffMillis)
        analyticsManager.trackNotificationSettingsChanged(alertType = "match:follow", isEnabled = true)
    }

    fun onAlertPresetSelected(presetId: String) = viewModelScope.launch(errorHandler) {
        alertPreferenceUseCase.selectPreset(AlertEntity.MATCH, matchDetail.matchId, presetId)
        analyticsManager.trackNotificationSettingsChanged(alertType = "match:$presetId", isEnabled = presetId != AlertPresets.OFF)
    }

    fun onAlertKindToggled(kind: AlertKind) = viewModelScope.launch(errorHandler) {
        val selection = alertSelection.value ?: return@launch
        alertPreferenceUseCase.toggleKind(selection, kind)
        analyticsManager.trackNotificationSettingsChanged(alertType = "match:${kind.topic}", isEnabled = kind !in selection.kinds)
    }

    private val _isFetchingFreshData = MutableStateFlow(_matchDetails.value is Result.Success)
    val isFetchingFreshData: StateFlow<Boolean> = _isFetchingFreshData.asStateFlow()

    private val _pollStats = MutableStateFlow(PollStats())
    val pollStats = _pollStats.asStateFlow()

    private val _userVote = MutableStateFlow<String?>(null)
    val userVote = _userVote.asStateFlow()

    private val _tabs = MutableStateFlow<List<MatchItem>>(emptyList())
    val tabs = _tabs.asStateFlow()

    private val _isPredictionUnlocked = MutableStateFlow(false)
    val isPredictionUnlocked = _isPredictionUnlocked.asStateFlow()

    private val _rewardedAdUnit = MutableStateFlow<com.football.model.AdUnit?>(null)
    val rewardedAdUnit: StateFlow<com.football.model.AdUnit?> = _rewardedAdUnit.asStateFlow()

    private val _predictions = MutableStateFlow<Result<FixturePredictions>>(Result.Loading())
    val predictions: StateFlow<Result<FixturePredictions>> = _predictions.asStateFlow()

    private val _odds = MutableStateFlow<Result<Odds>?>(null)
    val odds: StateFlow<Result<Odds>?> = _odds.asStateFlow()

    private val _h2h = MutableStateFlow<Result<FixtureH2H>>(Result.Loading())
    val h2h: StateFlow<Result<FixtureH2H>> = _h2h.asStateFlow()

    init {
        startLiveMatchSocketIfNeeded(matchDetail.statusShort)
        loadMatchDetailsOnce()
        loadUserVote()
        loadPollStats()
        loadPredictions()
        loadOdds()
        loadH2H()
        preloadRewardedAd()
    }

    private fun preloadRewardedAd() {
        viewModelScope.launch(errorHandler) {
            matchUseCase.getRewardedAdUnit().collectLatest { adUnit ->
                _rewardedAdUnit.value = adUnit
            }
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
        viewModelScope.launch(errorHandler) {
            matchUseCase.getPredictions(matchDetail.matchId)
                .collectLatest { result ->
                    _predictions.value = result
                }
        }
    }

    private fun loadOdds() {
        viewModelScope.launch(errorHandler) {
            matchUseCase.getOdds(OddsQuery(fixtureId = matchDetail.matchId.toIntOrDefault()))
                .collectLatest { result ->
                    _odds.value = result
                }
        }
    }

    private fun loadH2H() {
        viewModelScope.launch(errorHandler) {
            val teams = matchDetail.matchId.split("-")
            if (teams.size == 2) {
                matchUseCase.getHead2Head(H2HQuery(h2h = matchDetail.matchId))
                    .collectLatest { result ->
                        _h2h.value = result
                    }
            } else {
                matchDetails
                    .filterIsInstance<Result.Success<FixtureDetail.Response>>()
                    .mapNotNull { result ->
                        val homeId = result.data.teams?.home?.id
                        val awayId = result.data.teams?.away?.id
                        if (homeId != null && awayId != null) "$homeId-$awayId" else null
                    }
                    .distinctUntilChanged()
                    .flatMapLatest { h2hKey ->
                        matchUseCase.getHead2Head(H2HQuery(h2h = h2hKey))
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

    private var matchDetailsJob: kotlinx.coroutines.Job? = null

    fun loadMatchDetailsOnce() {
        matchDetailsJob?.cancel()
        matchDetailsJob = viewModelScope.launch(errorHandler) {
            _isFetchingFreshData.value = true
            matchUseCase.getFixtureDetail(FixtureQuery(id = matchDetail.matchId.toIntOrNull()))
                .collectLatest { result ->
                    when (result) {
                        is Result.Success -> {
                            _matchDetails.value = Result.Success(result.data)
                            updateTabs(result.data)
                            _isFetchingFreshData.value = false
                            startLiveMatchSocketIfNeeded(result.data.fixture?.status?.short)
                        }

                        is Result.Loading -> {
                            if (_matchDetails.value !is Result.Success) {
                                _matchDetails.value = Result.Loading()
                            }
                        }

                        is Result.Error -> {
                            if (_matchDetails.value !is Result.Success) {
                                _matchDetails.value = Result.Error(result.exception)
                            }
                            _isFetchingFreshData.value = false
                        }
                    }
                }
        }
    }

    private var liveSocketJob: kotlinx.coroutines.Job? = null

    private fun startLiveMatchSocketIfNeeded(statusShort: String?) {
        val isFinished = statusShort in listOf("FT", "AET", "PEN", "CANC", "ABD", "PST", "WO")
        if (isFinished) {
            liveSocketJob?.cancel()
            liveSocketJob = null
            return
        }

        val isLive = statusShort.isNullOrEmpty() || statusShort in liveMatchesShortTags()
        if (!isLive || liveSocketJob?.isActive == true) {
            return
        }

        val fixtureId = matchDetail.matchId.toLongOrNull() ?: return
        liveSocketJob = viewModelScope.launch(errorHandler) {
            Timber.d("Starting LiveMatch WebSocket for fixtureId=$fixtureId (status=$statusShort)")
            matchUseCase.observeLiveMatch(fixtureId).collectLatest { update ->
                Timber.d("Received LiveMatch WebSocket update for fixtureId=$fixtureId: $update")
                val current = (_matchDetails.value as? Result.Success)?.data
                if (current != null) {
                    val updated = matchUseCase.applyLiveUpdate(current, update)
                    _matchDetails.value = Result.Success(updated)
                    val newStatus = update.status?.short ?: updated.fixture?.status?.short
                    if (newStatus in listOf("FT", "AET", "PEN", "CANC", "ABD", "PST", "WO")) {
                        Timber.d("Match finished with status $newStatus, stopping LiveMatch WebSocket")
                        liveSocketJob?.cancel()
                        liveSocketJob = null
                    }
                }
            }
        }
    }

    private fun updateTabs(detail: FixtureDetail.Response) {
        _tabs.value = matchUseCase.calculateAvailableTabs(detail)
    }

    override fun onCleared() {
        super.onCleared()
        liveSocketJob?.cancel()
        liveSocketJob = null
    }

    fun loadUserVote() {
        viewModelScope.launch(errorHandler) {
            matchUseCase.getPollVote(matchDetail.matchId.toIntOrDefault()).collectLatest {
                _userVote.value = it
            }
        }
    }

    fun loadPollStats() {
        viewModelScope.launch(errorHandler) {
            try {
                val stats = matchUseCase.getGlobalPollStats(matchDetail.matchId.toIntOrDefault())
                _pollStats.value = stats
            } catch (e: Exception) {
                Timber.e(e, "Error loading poll stats")
            }
        }
    }

    fun submitVote(fixtureId: Int, vote: String) {
        viewModelScope.launch(errorHandler) {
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

    fun logPollShare(option: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.POLL_ACTION,
                listOf(
                    AnalyticsEvent.Param(
                        AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.SHARE_PREDICTION
                    ),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.POLL_ID, matchDetail.matchId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.MATCH_ID, matchDetail.matchId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.VOTE_OPTION, option)
                )
            )
        )
    }

    fun logMatchTabSwitched(fromTab: String, toTab: String) {
        analyticsManager.trackMatchTabSwitched(
            fixtureId = matchDetail.matchId,
            fromTab = fromTab,
            toTab = toTab
        )
    }

    fun logXgStatsViewed(xgHome: Double, xgAway: Double) {
        analyticsManager.trackXgStatsViewed(
            fixtureId = matchDetail.matchId,
            xgHome = xgHome,
            xgAway = xgAway
        )
    }

    fun logShotMapInteracted(playerName: String, shotResult: String, xgValue: Double) {
        analyticsManager.trackShotMapInteracted(
            fixtureId = matchDetail.matchId,
            playerName = playerName,
            shotResult = shotResult,
            xgValue = xgValue
        )
    }

    fun logPlayerRatingClicked(playerId: String, playerName: String, rating: String) {
        analyticsManager.trackPlayerRatingClicked(
            fixtureId = matchDetail.matchId,
            playerId = playerId,
            playerName = playerName,
            rating = rating
        )
    }

    fun logFixtureCardClicked(fixture: com.football.model.Fixtures.Response, sourceScreen: String = "h2h") {
        analyticsManager.trackFixtureCardClicked(
            fixtureId = fixture.fixture?.id?.toString() ?: "",
            homeTeam = fixture.teams?.home?.name ?: "",
            awayTeam = fixture.teams?.away?.name ?: "",
            leagueName = fixture.league?.name ?: "",
            matchStatus = fixture.fixture?.status?.short ?: "",
            sourceScreen = sourceScreen
        )
    }

    fun logPollViewed(pollId: String, pollQuestion: String, fixtureId: String) {
        analyticsManager.trackPollViewed(
            pollId = pollId,
            pollQuestion = pollQuestion,
            fixtureId = fixtureId
        )
    }

    fun logPollOptionVoted(pollId: String, fixtureId: String, selectedOptionId: String) {
        analyticsManager.trackPollOptionVoted(
            pollId = pollId,
            fixtureId = fixtureId,
            selectedOptionId = selectedOptionId
        )
    }

    fun getMatchStatSum(stats: List<FixtureDetail.Response.Statistic?>?): Map<Int, Pair<Int, List<Int>>> {
        return matchUseCase.getMatchStatSum(stats)
    }

    fun getMotmPlayerId(detail: FixtureDetail.Response): Int? {
        return matchUseCase.getMotmPlayerId(detail)
    }

    fun onIntent(intent: MatchDetailUiIntent) {
        when (intent) {
            is MatchDetailUiIntent.RefreshDetails -> loadMatchDetailsOnce()
            is MatchDetailUiIntent.SubmitVote -> submitVote(intent.fixtureId, intent.vote)
            is MatchDetailUiIntent.RewardEarned -> handleRewardEarned()
            is MatchDetailUiIntent.LogScreen -> logEvent(intent.name)
            is MatchDetailUiIntent.LogShareMatch -> logShareMatch()
            is MatchDetailUiIntent.LogPollView -> logPollView()
            is MatchDetailUiIntent.LogPollVote -> logPollVote(intent.option)
            is MatchDetailUiIntent.LogPollSkip -> logPollSkip()
            is MatchDetailUiIntent.LogPollUnlockClicked -> logPollUnlockClicked()
            is MatchDetailUiIntent.LogPollShare -> logPollShare(intent.option)
            is MatchDetailUiIntent.LogMatchTabSwitched -> logMatchTabSwitched(intent.fromTab, intent.toTab)
            is MatchDetailUiIntent.LogXgStatsViewed -> logXgStatsViewed(intent.xgHome, intent.xgAway)
            is MatchDetailUiIntent.LogShotMapInteracted -> logShotMapInteracted(intent.playerName, intent.shotResult, intent.xgValue)
            is MatchDetailUiIntent.LogPlayerRatingClicked -> logPlayerRatingClicked(intent.playerId, intent.playerName, intent.rating)
            is MatchDetailUiIntent.LogFixtureCardClicked -> logFixtureCardClicked(intent.fixture, intent.sourceScreen)
            is MatchDetailUiIntent.LogPollViewed -> logPollViewed(intent.pollId, intent.pollQuestion, intent.fixtureId)
            is MatchDetailUiIntent.LogPollOptionVoted -> logPollOptionVoted(intent.pollId, intent.fixtureId, intent.selectedOptionId)
        }
    }
}
