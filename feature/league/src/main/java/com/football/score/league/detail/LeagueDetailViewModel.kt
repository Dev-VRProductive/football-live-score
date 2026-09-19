package com.football.score.league.detail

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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LeagueDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val leagueUseCase: LeagueUseCase,
    private val matchesUseCase: MatchUseCase,
    private val standingUseCase: StandingUseCase,
    private val playerUseCase: PlayerUseCase,
    private val followingUseCase: FavoriteUseCase,
    private val analyticsHelper: AnalyticsHelper,
    private val reviewPrompter: com.football.common.ReviewPrompter,
) : ViewModel() {
    private var _tabColor: MutableStateFlow<Long> = MutableStateFlow(0xFF4CAF50)
    val tabColor: Flow<Long> get() = _tabColor

    private var _selectedYear: MutableStateFlow<Int?> = MutableStateFlow(null)
    var selectedYear: MutableStateFlow<Int?> = _selectedYear
    private val _profileState = MutableStateFlow<HashMap<Int, List<TopPlayerStats>?>?>(null)
    val profileState: StateFlow<HashMap<Int, List<TopPlayerStats>?>?> get() = _profileState
    private var _seasons: MutableStateFlow<List<Int>?> = MutableStateFlow(null)
    val seasons: MutableStateFlow<List<Int>?> = _seasons
    private var _isFollowing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isLeagueFollowing: Flow<Boolean> get() = _isFollowing
    val leagueId = savedStateHandle.toRoute<LeagueDetailRoute>().leagueId
    val name = savedStateHandle.toRoute<LeagueDetailRoute>().name
    val logo = savedStateHandle.toRoute<LeagueDetailRoute>().logo

    private var _leagues: MutableStateFlow<Leagues.Response?> = MutableStateFlow(null)
    val leagueItem: Flow<Leagues.Response?> get() = _leagues

    // Distinct from `leagueItem` being null while still loading: this is only set when the fetch
    // has actually failed, so the UI can tell "loading" and "failed" apart instead of both
    // rendering as an indefinite shimmer placeholder.
    private var _leagueError: MutableStateFlow<Throwable?> = MutableStateFlow(null)
    val leagueError: Flow<Throwable?> get() = _leagueError

    fun getLeagueById(leagueId: Int) {
        viewModelScope.launch {
            _leagueError.emit(null)
            leagueUseCase.getLeagueById(leagueId).collectLatest {
                when (it) {
                    is Result.Error -> {
                        _leagues.emit(null)
                        _leagueError.emit(it.exception)
                    }

                    is Result.Loading -> {

                    }

                    is Result.Success -> {
                        val items = mutableListOf<Int>()
                        _leagues.emit(it.data.response?.firstOrNull())
                        val league = it.data.response?.firstOrNull()
                        league?.seasons?.map {
                            items.add(it?.year ?: 0)
                        }
                        _seasons.emit(items.reversed())
                        if (items.isNotEmpty()) {
                            updateSelectedYear(
                                items.last()
                            )
                        } else {
                            updateSelectedYear(2025)
                        }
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

    fun getMatches(leagueId: String, season: String) =
        matchesUseCase.getLeagueFixtures(
            FixtureQuery(
                leagueId = leagueId.toIntOrNull(),
                season = season.toIntOrNull()
            )
        )

    private val _knockoutBracketState =
        MutableStateFlow<Result<List<Pair<String, List<Pair<MatchUiModel?, Int?>>>>>>(Result.Loading())
    val knockoutBracketState: StateFlow<Result<List<Pair<String, List<Pair<MatchUiModel?, Int?>>>>>> get() = _knockoutBracketState

    fun loadKnockoutBracket(leagueId: String, season: String) {
        viewModelScope.launch(Dispatchers.IO) {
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
        )
            .cachedIn(viewModelScope)

    fun updateSelectedYear(year: Int) {
        _selectedYear.value = year
        leagueUseCase.updateSelectYear(year)
    }

    fun getLeagueTabs() = leagueUseCase.getLeagueTabs()
    fun checkTeamFollowing(leagueId: String) = viewModelScope.launch {
        followingUseCase.isLeagueFavorite(leagueId).collectLatest {
            if (it != null && it.id != null) {
                _isFollowing.emit(true)
            } else {
                _isFollowing.emit(false)

            }
        }
    }

    fun isProfileStatEmpty(): Boolean {
        return profileState.value?.values?.all { it.isNullOrEmpty() } == true
    }

    fun getPlayerStats(leagueId: String, season: Int) {
        try {
            viewModelScope.launch(Dispatchers.IO) {
                playerUseCase.getLeaguePlayerStatistics(
                    PlayerQuery(
                        leagueId = leagueId.toIntOrNull(),
                        season = season
                    )
                ).collectLatest {
                    when (it) {
                        is Result.Error -> {
                        }

                        is Result.Loading -> {

                        }

                        is Result.Success -> {
                            _profileState.emit(it.data)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun logEvent(tab: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "league|${leagueId}|${tab}|${name}"))
            )
        )
    }

    fun logFavoriteAction() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.FAV_ACTION,
                listOf(
                    AnalyticsEvent.Param(key = SCREEN_NAME, "league|${leagueId}|${name}"),
                    AnalyticsEvent.Param(key = FAV_TYPE, AnalyticsEvent.FavoriteType.LEAGUE)
                )
            )
        )
    }

    fun updateTabColor(color: Long) {
        viewModelScope.launch {
            _tabColor.emit(color)
        }
    }

    fun addLeagueToFollowing(team: League) = viewModelScope.launch {
        followingUseCase.addLeagueToFavorite(team)
        _isFollowing.emit(true)
        reviewPrompter.tryPromptReview()
    }

    fun removeLeagueToFollowing(team: League) = viewModelScope.launch {
        followingUseCase.removeLeagueToFavorite(team)
        _isFollowing.emit(false)
    }

    suspend fun getDetailAdUnit() = leagueUseCase.getDetailAdUnit()

}