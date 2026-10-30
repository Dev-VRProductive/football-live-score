package com.football.score.matches.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.extensions.liveMatches
import com.football.common.network.Dispatcher
import com.football.common.network.NiaDispatchers
import com.football.common.result.Result
import com.football.domain.domain.FavoriteUseCase
import com.football.domain.domain.MatchUseCase
import com.football.model.FixtureQuery
import com.football.model.ListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

sealed interface MatchUiIntent {
    data class RefreshLiveCount(val date: String) : MatchUiIntent
    data object ToggleSortByTime : MatchUiIntent
    data object CollapseAllLeagues : MatchUiIntent
    data object ExpandAllLeagues : MatchUiIntent
    data object ToggleOnlyFavorites : MatchUiIntent
    data class SetOnlyFavorites(val value: Boolean) : MatchUiIntent
    data object ToggleLive : MatchUiIntent
    data class LogScreenEvent(val date: String) : MatchUiIntent
    data class LogErrorReportEvent(val date: String) : MatchUiIntent
    data class LogFixtureCardClicked(val fixture: com.football.model.Fixtures.Response, val sourceScreen: String = "matches") : MatchUiIntent
    data class LogApiError(val endpoint: String, val errorCode: Int, val errorMessage: String) : MatchUiIntent
}

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val matchUseCase: MatchUseCase,
    private val favoriteUseCase: FavoriteUseCase,
    private val analyticsHelper: AnalyticsHelper,
    @param:Dispatcher(NiaDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
    @param:Dispatcher(NiaDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "MatchViewModel unhandled coroutine exception")
    }

    private val _isLive: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val live: Flow<Boolean> get() = _isLive

    private val _liveMatchCount = MutableStateFlow(0)
    val liveMatchCount: Flow<Int> get() = _liveMatchCount

    private val _sortByTime = MutableStateFlow(false)
    val sortByTime: Flow<Boolean> get() = _sortByTime

    private val _leagueExpansionCommand = MutableStateFlow<LeagueExpansionCommand?>(null)
    val leagueExpansionCommand: Flow<LeagueExpansionCommand?> get() = _leagueExpansionCommand

    private val _followedTeamIds = MutableStateFlow<Set<Int>>(emptySet())
    val followedTeamIds: Flow<Set<Int>> get() = _followedTeamIds

    private val _followedLeagueIds = MutableStateFlow<Set<Int>>(emptySet())
    val followedLeagueIds: Flow<Set<Int>> get() = _followedLeagueIds

    private val _favoritesVersion = MutableStateFlow(0L)
    val favoritesVersion: Flow<Long> get() = _favoritesVersion

    private var activeDate: String = ""
    private var liveCountJob: Job? = null

    private val _onlyFavorites = MutableStateFlow(true)
    val onlyFavorites: Flow<Boolean> get() = _onlyFavorites

    private val fetchedQueryKeys = ConcurrentHashMap.newKeySet<String>()

    init {
        observeFavorites()
        observeLiveShortcut()
    }

    /** "Live matches" launcher shortcut: switch Live on (it only turns it on, never off). */
    private fun observeLiveShortcut() {
        viewModelScope.launch {
            com.football.common.AppShortcuts.liveRequested.collect { requested ->
                if (requested) {
                    _isLive.value = true
                    com.football.common.AppShortcuts.consumeLive()
                }
            }
        }
    }

    private fun observeFavorites() {
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            combine(
                favoriteUseCase.getAllTeams(),
                favoriteUseCase.getAllLeagues()
            ) { teams, leagues ->
                Pair(
                    teams.mapNotNull { it.id }.toSet(),
                    leagues.mapNotNull { it.id }.toSet()
                )
            }.distinctUntilChanged()
                .collectLatest { (teamIds, leagueIds) ->
                    _followedTeamIds.value = teamIds
                    _followedLeagueIds.value = leagueIds
                    _favoritesVersion.value = System.currentTimeMillis()
                    fetchedQueryKeys.clear()
                    if (activeDate.isNotBlank()) {
                        refreshLiveMatchCount(activeDate)
                    }
                }
        }
    }

    fun dispatch(intent: MatchUiIntent) {
        when (intent) {
            is MatchUiIntent.RefreshLiveCount -> refreshLiveMatchCount(intent.date)
            is MatchUiIntent.ToggleSortByTime -> toggleSortByTime()
            is MatchUiIntent.CollapseAllLeagues -> collapseAllLeagues()
            is MatchUiIntent.ExpandAllLeagues -> expandAllLeagues()
            is MatchUiIntent.ToggleOnlyFavorites -> toggleOnlyFavorites()
            is MatchUiIntent.SetOnlyFavorites -> setOnlyFavorites(intent.value)
            is MatchUiIntent.ToggleLive -> toggleLive()
            is MatchUiIntent.LogScreenEvent -> logScreenEvent(intent.date)
            is MatchUiIntent.LogErrorReportEvent -> logErrorReportEvent(intent.date)
            is MatchUiIntent.LogFixtureCardClicked -> logFixtureCardClicked(intent.fixture, intent.sourceScreen)
            is MatchUiIntent.LogApiError -> logApiError(intent.endpoint, intent.errorCode, intent.errorMessage)
        }
    }

    fun refreshLiveMatchCount(date: String) {
        activeDate = date
        liveCountJob?.cancel()
        liveCountJob = viewModelScope.launch(ioDispatcher + exceptionHandler) {
            matchUseCase.getLiveMatchCount(date, ZoneId.systemDefault().toString(), onlyFavorites = true)
                .collectLatest { count ->
                    _liveMatchCount.value = count
                }
        }
    }

    fun toggleSortByTime() {
        _sortByTime.value = !_sortByTime.value
    }

    fun collapseAllLeagues() {
        _leagueExpansionCommand.value =
            LeagueExpansionCommand(LeagueExpansionCommand.Type.COLLAPSE_ALL)
    }

    fun expandAllLeagues() {
        _leagueExpansionCommand.value =
            LeagueExpansionCommand(LeagueExpansionCommand.Type.EXPAND_ALL)
    }

    data class LeagueExpansionCommand(val type: Type, val id: Long = System.nanoTime()) {
        enum class Type { COLLAPSE_ALL, EXPAND_ALL }
    }

    fun toggleOnlyFavorites() {
        _onlyFavorites.value = !_onlyFavorites.value
    }

    fun setOnlyFavorites(value: Boolean) {
        _onlyFavorites.value = value
    }

    fun hasFetchedBefore(
        date: String,
        isLive: Boolean,
        onlyFavorites: Boolean = true
    ): Boolean = fetchedQueryKeys.contains(fetchedQueryKey(date, isLive, onlyFavorites))

    private fun fetchedQueryKey(
        date: String,
        isLive: Boolean,
        onlyFavorites: Boolean = true
    ) = "$date-$isLive-$onlyFavorites"

    fun toggleLive() {
        _isLive.value = !_isLive.value
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.COMMON_ACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.LIVE
                    )
                )
            )
        )
    }

    suspend fun getAdListing() = matchUseCase.getListingAdUnit()
    suspend fun getDetailAdListing() = matchUseCase.getDetailAdUnit()

    fun logScreenEvent(date: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_TAB,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "matches|$date"))
            )
        )
    }

    fun logErrorReportEvent(date: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.ERROR_REPORT,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "matches|$date"))
            )
        )
    }

    fun logFixtureCardClicked(fixture: com.football.model.Fixtures.Response, sourceScreen: String = "matches") {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.FIXTURE_CARD_CLICKED,
                listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.FIXTURE_ID, fixture.fixture?.id?.toString() ?: ""),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.HOME_TEAM, fixture.teams?.home?.name ?: ""),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.AWAY_TEAM, fixture.teams?.away?.name ?: ""),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.LEAGUE_NAME, fixture.league?.name ?: ""),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.MATCH_STATUS, fixture.fixture?.status?.short ?: ""),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.SOURCE_SCREEN, sourceScreen),
                )
            )
        )
    }

    fun logApiError(endpoint: String, errorCode: Int, errorMessage: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.API_ERROR_ENCOUNTERED,
                listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ENDPOINT, endpoint),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ERROR_CODE, errorCode.toString()),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ERROR_MESSAGE, errorMessage),
                )
            )
        )
    }

    fun getMatches(
        date: String,
        isLive: Boolean,
        onlyFavorites: Boolean = true
    ): Flow<Result<List<ListItem>>> = channelFlow {
        val status = if (isLive) liveMatches() else null
        val query = FixtureQuery(
            date = date,
            timezone = ZoneId.systemDefault().toString(),
            status = status
        )

        matchUseCase.getFixtures(query, onlyFavorites).collectLatest { result ->
            if (result is Result.Success) {
                val flattenedList = withContext(defaultDispatcher) {
                    mapToFlattenedList(result.data)
                }
                fetchedQueryKeys.add(fetchedQueryKey(date, isLive, onlyFavorites))
                send(Result.Success(flattenedList))
            } else {
                if (result is Result.Error) {
                    logApiError("fixtures", 500, result.exception.message ?: "Fixtures loading error")
                }
                send(result)
            }
        }
    }.flowOn(ioDispatcher)

    fun getMatchesWithPullToRefresh(
        date: String,
        isLive: Boolean,
        onlyFavorites: Boolean = true
    ): Flow<Result<List<ListItem>>> = channelFlow {
        val status = if (isLive) liveMatches() else null
        val query = FixtureQuery(
            date = date,
            timezone = ZoneId.systemDefault().toString(),
            status = status
        )
        matchUseCase.getFixtures(query, onlyFavorites, forceRefresh = true).collectLatest { result ->
            if (result is Result.Success) {
                val flattenedList = withContext(defaultDispatcher) {
                    mapToFlattenedList(result.data)
                }
                fetchedQueryKeys.add(fetchedQueryKey(date, isLive, onlyFavorites))
                send(Result.Success(flattenedList))
            } else {
                if (result is Result.Error) {
                    logApiError("fixtures_refresh", 500, result.exception.message ?: "Fixtures refresh error")
                }
                send(result)
            }
        }
    }.flowOn(ioDispatcher)

    internal fun mapToFlattenedList(data: List<ListItem>): List<ListItem> {
        return matchUseCase.flattenFixtureList(data)
    }
}