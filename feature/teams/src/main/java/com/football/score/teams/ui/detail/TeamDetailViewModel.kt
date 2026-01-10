package com.football.score.teams.ui.detail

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
import com.football.common.extensions.TeamDetailRoute
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.common.Param
import com.football.domain.domain.FavoriteUseCase
import com.football.domain.domain.LeagueUseCase
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.StandingUseCase
import com.football.domain.domain.TeamUseCase
import com.football.model.Leagues
import com.football.model.ListItem
import com.football.model.Player
import com.football.model.PlayerSquad
import com.football.model.Team
import com.football.model.Teams
import com.football.model.Transfers
import com.football.model.TeamQuery
import com.football.model.StandingQuery
import com.football.model.LeagueQuery
import com.football.model.FixtureQuery
import com.football.model.TransferQuery
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class TeamDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val teamUseCase: TeamUseCase,
    private val matchUseCase: MatchUseCase,
    private val leagueUseCase: LeagueUseCase,
    private val favoriteUseCase: FavoriteUseCase,
    private val standingUseCase: StandingUseCase,
    private val analyticsHelper: AnalyticsHelper,
    private val reviewPrompter: com.football.common.ReviewPrompter,
) :
    ViewModel() {
    private var _teamLeagueSeasons: MutableStateFlow<Leagues?> = MutableStateFlow(null)
    val teamLeagueSeasons: Flow<Leagues?> get() = _teamLeagueSeasons

    private var _isFollowing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isTeamFollowing: Flow<Boolean> get() = _isFollowing

    var playersIdsConcat = ""
    private var _teamInfo: MutableStateFlow<Teams.Response?> = MutableStateFlow(null)
    val teamInfo: Flow<Teams.Response?> get() = _teamInfo

    private var _teamTransfers: MutableStateFlow<Result<Transfers>?> = MutableStateFlow(null)
    val teamTransfers: Flow<Result<Transfers>?> get() = _teamTransfers

    private var _teamPlayers: MutableStateFlow<Result<PlayerSquad>?> = MutableStateFlow(null)
    val teamPlayers: Flow<Result<PlayerSquad>?> get() = _teamPlayers


    private var _tabColor: MutableStateFlow<Long> = MutableStateFlow(0xFF4CAF50)
    val tabColor: Flow<Long> get() = _tabColor
    val teamDetailInfo = savedStateHandle.toRoute<TeamDetailRoute>()
    private fun loadTeamInfo(teamId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            teamUseCase.getTeamsById(
                TeamQuery(id = teamId.toIntOrNull())
            ).collectLatest {
                when (it) {
                    is Result.Success -> {
                        _teamInfo.emit(it.data.response.firstOrNull())
                    }

                    is Result.Error -> {

                    }

                    is Result.Loading -> {

                    }
                }
            }
        }
    }

    fun appendPlayerIds(players: List<Player?>?, maxItems: Int = 20) {
        val playerIds = players?.take(maxItems)?.filterNotNull()?.map { it.id.toStringOrEmpty() }
        playersIdsConcat = playerIds?.joinToString("-").toStringOrEmpty()
    }

    fun getStanding(league: Int, season: Int) = standingUseCase.getStandings(
        StandingQuery(
            leagueId = league,
            season = season
        )
    )

    fun updateTabColor(color: Long) {
        viewModelScope.launch {
            _tabColor.emit(color)
        }
    }

    fun loadTeamLeagues(teamId: String) {

        loadTeamInfo(teamId)
        viewModelScope.launch {
            leagueUseCase.getLeagues(
                LeagueQuery(
                    teamId = teamId.toIntOrNull()
                )
            ).collectLatest {
                when (it) {
                    is Result.Error -> {

                    }

                    is Result.Loading -> {

                    }

                    is Result.Success -> {
                        _teamLeagueSeasons.emit(it.data)
                        val uniqueSeasons = mutableSetOf<Int>()
                        val league = it.data.response
                        league?.firstOrNull {
                            it?.seasons?.forEach {
                                uniqueSeasons.add(it?.year ?: 0)
                            }
                            true
                        }
                        uniqueSeasons.addAll(uniqueSeasons.sorted().sortedDescending())

                    }
                }

            }
        }
    }

    fun getMatches(teamId: String): Flow<PagingData<ListItem>> =
        matchUseCase.getMatches(
            FixtureQuery(
                teamId = teamId.toIntOrNull(),
                timezone = ZoneId.systemDefault().toString()
            )
        ).cachedIn(viewModelScope)

    fun getTrophies(teamId: String) = teamUseCase.getTrophies(teamId)

    fun getTeamStats(teamId: String, league: Int, season: Int) = teamUseCase.getTeamStats(
        TeamQuery(
            id = teamId.toIntOrNull(),
            leagueId = league,
            season = season
        )
    )


    fun getTeamTransfers(teamId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            teamUseCase.getTeamTransfers(
                TransferQuery(team = teamId.toIntOrNull())
            ).collectLatest {
                when (it) {
                    is Result.Error -> {
                        _teamTransfers.emit(Result.Error(it.exception))
                        _teamPlayers.emit(Result.Error(it.exception))
                    }

                    is Result.Loading -> {
                        _teamTransfers.emit(Result.Loading())
                        _teamPlayers.emit(Result.Loading())

                    }

                    is Result.Success -> {
                        _teamTransfers.emit(Result.Success(it.data.first))
                        _teamPlayers.emit(Result.Success(it.data.second))
                    }
                }
            }
        }
    }


    fun checkTeamFollowing(teamId: String) = viewModelScope.launch {
        favoriteUseCase.isTeamFollowing(teamId).collectLatest {
            if (it?.id != null) {
                _isFollowing.emit(true)
            } else {
                _isFollowing.emit(false)

            }
        }
    }

    fun logEvent(tab: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(
                    AnalyticsEvent.Param(
                        key = SCREEN_NAME,
                        "teams|${teamDetailInfo.teamId}|${tab}|${teamDetailInfo.teamName}"
                    )
                )
            )
        )
    }

    fun logFavoriteAction() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.FAV_ACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = SCREEN_NAME,
                        "teams|${teamDetailInfo.teamId}|${teamDetailInfo.teamName}"
                    ),
                    AnalyticsEvent.Param(key = FAV_TYPE, AnalyticsEvent.FavoriteType.TEAM)
                )
            )
        )
    }

    fun addTeamToFollowing(team: Team) = viewModelScope.launch {
        favoriteUseCase.addTeamToFavorite(team)
        _isFollowing.emit(true)
        reviewPrompter.tryPromptReview()
    }

    fun removeTeamToFollowing(team: Team) = viewModelScope.launch {
        favoriteUseCase.removeTeamToFollowing(team)
        _isFollowing.emit(false)
    }

    suspend fun getDetailAdUnit() = teamUseCase.getDetailAdUnit()


}