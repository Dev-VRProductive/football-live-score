package com.football.score.league.detail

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
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.FAV_TYPE
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.ReviewPrompter
import com.football.common.extensions.LeagueDetailRoute
import com.football.common.result.Result
import com.football.domain.domain.FavoriteUseCase
import com.football.domain.domain.LeagueUseCase
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.PlayerUseCase
import com.football.domain.domain.StandingUseCase
import com.football.model.FixtureQuery
import com.football.model.League
import com.football.model.Leagues
import com.football.model.MatchUiModel
import com.football.model.PlayerQuery
import com.football.model.PlayerStatistics
import com.football.model.StandingQuery
import com.football.model.TopPlayerStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import com.football.score.league.detail.tabItem.SeasonResult
import com.football.score.league.detail.tabItem.finalResult
import com.football.score.league.detail.tabItem.standingsResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface LeagueDetailUiIntent {
    data class LoadLeague(val leagueId: Int) : LeagueDetailUiIntent
    data class SelectYear(val year: Int) : LeagueDetailUiIntent
    data class UpdateTabColor(val color: Long) : LeagueDetailUiIntent
    data class ToggleFollow(val league: League, val isFollowing: Boolean) : LeagueDetailUiIntent
    data class LogTabEvent(val tab: String) : LeagueDetailUiIntent
}

@HiltViewModel
class LeagueDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val leagueUseCase: LeagueUseCase,
    private val matchesUseCase: MatchUseCase,
    private val standingUseCase: StandingUseCase,
    private val playerUseCase: PlayerUseCase,
    private val followingUseCase: FavoriteUseCase,
    private val alertPreferenceUseCase: AlertPreferenceUseCase,
    private val analyticsHelper: AnalyticsHelper,
    private val reviewPrompter: ReviewPrompter,
    private val analyticsManager: com.football.analytics.AnalyticsManager = com.football.analytics.AnalyticsManager(analyticsHelper),
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "LeagueDetailViewModel unhandled coroutine exception")
        _leagueError.value = throwable
    }

    private val _tabColor = MutableStateFlow(0xFF4CAF50)
    val tabColor: Flow<Long> get() = _tabColor

    private val _selectedYear = MutableStateFlow<Int?>(null)
    val selectedYear: StateFlow<Int?> = _selectedYear.asStateFlow()

    private val _profileState = MutableStateFlow<HashMap<Int, List<TopPlayerStats>?>?>(null)
    val profileState: StateFlow<HashMap<Int, List<TopPlayerStats>?>?> get() = _profileState

    private val _seasons = MutableStateFlow<List<Int>?>(null)
    val seasons: StateFlow<List<Int>?> = _seasons.asStateFlow()

    private val _isFollowing = MutableStateFlow(false)
    val isLeagueFollowing: Flow<Boolean> get() = _isFollowing

    val leagueId = savedStateHandle.toRoute<LeagueDetailRoute>().leagueId
    val name = savedStateHandle.toRoute<LeagueDetailRoute>().name
    val logo = savedStateHandle.toRoute<LeagueDetailRoute>().logo

    private val _leagues = MutableStateFlow<Leagues.Response?>(null)
    val leagueItem: Flow<Leagues.Response?> get() = _leagues

    private val _leagueError = MutableStateFlow<Throwable?>(null)
    val leagueError: Flow<Throwable?> get() = _leagueError

    private val _knockoutBracketState =
        MutableStateFlow<Result<List<Pair<String, List<Pair<MatchUiModel?, Int?>>>>>>(Result.Loading())
    val knockoutBracketState: StateFlow<Result<List<Pair<String, List<Pair<MatchUiModel?, Int?>>>>>> get() = _knockoutBracketState

    fun dispatch(intent: LeagueDetailUiIntent) {
        when (intent) {
            is LeagueDetailUiIntent.LoadLeague -> getLeagueById(intent.leagueId)
            is LeagueDetailUiIntent.SelectYear -> updateSelectedYear(intent.year)
            is LeagueDetailUiIntent.UpdateTabColor -> updateTabColor(intent.color)
            is LeagueDetailUiIntent.ToggleFollow -> {
                if (intent.isFollowing) removeLeagueToFollowing(intent.league) else addLeagueToFollowing(intent.league)
            }
            is LeagueDetailUiIntent.LogTabEvent -> logEvent(intent.tab)
        }
    }

    fun getLeagueById(leagueId: Int) {
        viewModelScope.launch(exceptionHandler) {
            _leagueError.emit(null)
            leagueUseCase.getLeagueById(leagueId).collectLatest { result ->
                when (result) {
                    is Result.Error -> {
                        _leagues.emit(null)
                        _leagueError.emit(result.exception)
                    }
                    is Result.Loading -> {
                        // Loading state maintained
                    }
                    is Result.Success -> {
                        val league = result.data.response?.firstOrNull()
                        _leagues.emit(league)
                        val (reversedSeasons, defaultYear) = leagueUseCase.extractSeasonsFromLeague(league)
                        _seasons.emit(reversedSeasons)
                        updateSelectedYear(defaultYear)
                    }
                }
            }
        }
    }

    fun getInjuries(leagueId: String, season: String) =
        leagueUseCase.getInjuries(
            FixtureQuery(
                leagueId = leagueId.toIntOrNull(),
                season = season.toIntOrNull()
            )
        )

    fun getStanding(leagueId: String, season: String) =
        standingUseCase.getStandings(
            StandingQuery(
                leagueId = leagueId.toIntOrNull() ?: 0,
                season = season.toIntOrNull() ?: 0
            )
        )

    // Seasons tab: year -> result once loaded (null when there is none); absent while loading
    private val _seasonResults = MutableStateFlow<Map<Int, SeasonResult?>>(emptyMap())
    val seasonResults: StateFlow<Map<Int, SeasonResult?>> = _seasonResults.asStateFlow()
    private val requestedSeasons = mutableSetOf<Int>()

    /** Champion and runner-up of one season: from the final for a cup, else from the table. */
    fun loadSeasonResult(year: Int, isCup: Boolean, hasStandings: Boolean) {
        if (!requestedSeasons.add(year)) return
        val league = leagueId.toIntOrNull() ?: 0
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            val result = runCatching {
                when {
                    isCup -> finalResult(matchesUseCase.getLastFixture(league, year))
                    hasStandings -> (standingUseCase.getStandings(StandingQuery(leagueId = league, season = year))
                        .first { it !is Result.Loading } as? Result.Success)?.data?.let(::standingsResult)
                    else -> null
                }
            }.getOrNull()
            _seasonResults.update { it + (year to result) }
        }
    }

    fun getMatches(leagueId: String, season: String) =
        matchesUseCase.getLeagueFixtures(
            FixtureQuery(
                leagueId = leagueId.toIntOrNull(),
                season = season.toIntOrNull()
            )
        )

    fun loadKnockoutBracket(leagueId: String, season: String) {
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            _knockoutBracketState.value = Result.Loading()
            matchesUseCase.getKnockoutBracketFixtures(
                FixtureQuery(
                    leagueId = leagueId.toIntOrNull(),
                    season = season.toIntOrNull()
                )
            ).collectLatest {
                _knockoutBracketState.value = it
            }
        }
    }

    fun getLeaguePlayers(
        leagueId: Int?,
        season: Int?
    ): Flow<PagingData<PlayerStatistics.Response>> =
        playerUseCase.loadPlayerStats(
            PlayerQuery(
                leagueId = leagueId,
                season = season
            )
        ).cachedIn(viewModelScope)

    fun updateSelectedYear(year: Int) {
        _selectedYear.value = year
        leagueUseCase.updateSelectYear(year)
    }

    fun getLeagueTabs() = leagueUseCase.getLeagueTabs()

    fun checkTeamFollowing(leagueId: String) = viewModelScope.launch(exceptionHandler) {
        followingUseCase.isLeagueFavorite(leagueId).collectLatest {
            _isFollowing.emit(it?.id != null)
        }
    }

    fun isProfileStatEmpty(): Boolean {
        return profileState.value?.values?.all { it.isNullOrEmpty() } == true
    }

    private var playerStatsJob: Job? = null

    /** Stats for [season]: null while loading, an empty map when there are none or the call failed. */
    fun getPlayerStats(leagueId: String, season: Int) {
        playerStatsJob?.cancel()
        _profileState.value = null
        playerStatsJob = viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            playerUseCase.getLeaguePlayerStatistics(
                PlayerQuery(
                    leagueId = leagueId.toIntOrNull(),
                    season = season
                )
            ).collectLatest { result ->
                when (result) {
                    is Result.Success -> _profileState.emit(result.data)
                    // Otherwise the tab stays on its title with nothing under it
                    is Result.Error -> _profileState.emit(HashMap())
                    else -> Unit
                }
            }
        }
    }

    fun logEvent(tab: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "league|$leagueId|$tab|$name"))
            )
        )
    }

    fun logFavoriteAction() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.FAV_ACTION,
                listOf(
                    AnalyticsEvent.Param(key = SCREEN_NAME, "league|$leagueId|$name"),
                    AnalyticsEvent.Param(key = FAV_TYPE, AnalyticsEvent.FavoriteType.LEAGUE)
                )
            )
        )
    }

    fun updateTabColor(color: Long) {
        viewModelScope.launch(exceptionHandler) {
            _tabColor.emit(color)
        }
    }

    fun addLeagueToFollowing(league: League) = viewModelScope.launch(exceptionHandler) {
        // The alert sheet opening now asks for notification permission, so the app-wide prompt stays away
        followingUseCase.markNotificationPromptShown()
        followingUseCase.addLeagueToFavorite(league)
        _isFollowing.emit(true)
        logFavoriteAction()
        analyticsManager.trackFavoriteAdded(
            entityType = "league",
            entityId = league.id.toString(),
            entityName = league.name ?: "",
            sourceScreen = "league_detail"
        )
        reviewPrompter.tryPromptReview()
    }

    fun removeLeagueToFollowing(league: League) = viewModelScope.launch(exceptionHandler) {
        followingUseCase.removeLeagueToFavorite(league)
        _isFollowing.emit(false)
        logFavoriteAction()
        analyticsManager.trackFavoriteRemoved(
            entityType = "league",
            entityId = league.id.toString(),
            entityName = league.name ?: ""
        )
    }


    // Match alerts for this league: the bell and the alert sheet
    val alertSelection: StateFlow<AlertSelection?> = alertPreferenceUseCase
        .observeSelection(AlertEntity.LEAGUE, leagueId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onAlertPresetSelected(presetId: String) = viewModelScope.launch(exceptionHandler) {
        alertPreferenceUseCase.selectPreset(AlertEntity.LEAGUE, leagueId, presetId)
        analyticsManager.trackNotificationSettingsChanged(alertType = "league:$presetId", isEnabled = presetId != AlertPresets.OFF)
    }

    fun onAlertKindToggled(kind: AlertKind) = viewModelScope.launch(exceptionHandler) {
        val selection = alertSelection.value ?: return@launch
        alertPreferenceUseCase.toggleKind(selection, kind)
        analyticsManager.trackNotificationSettingsChanged(alertType = "league:${kind.topic}", isEnabled = kind !in selection.kinds)
    }

    suspend fun getDetailAdUnit() = leagueUseCase.getDetailAdUnit()
}