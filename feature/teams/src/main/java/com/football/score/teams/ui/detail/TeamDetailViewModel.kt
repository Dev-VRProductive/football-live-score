package com.football.score.teams.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.FAV_TYPE
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.ReviewPrompter
import com.football.common.extensions.TeamDetailRoute
import com.football.common.result.Result
import com.football.domain.domain.AlertPreferenceUseCase
import com.football.domain.domain.FavoriteUseCase
import com.football.domain.domain.LeagueUseCase
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.StandingUseCase
import com.football.domain.domain.TeamUseCase
import com.football.model.LeagueQuery
import com.football.model.Leagues
import com.football.model.Player
import com.football.model.PlayerSquad
import com.football.model.StandingQuery
import com.football.model.Team
import com.football.model.TeamQuery
import com.football.model.Teams
import com.football.model.TransferQuery
import com.football.model.Transfers
import com.football.model.alerts.AlertEntity
import com.football.model.alerts.AlertKind
import com.football.model.alerts.AlertPresets
import com.football.model.alerts.AlertSelection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.Year
import java.time.ZoneId
import com.football.score.teams.ui.detail.tabItem.TeamMatchesUiState
import com.football.score.teams.ui.detail.tabItem.splitTeamMatches
import javax.inject.Inject

sealed interface TeamDetailUiIntent {
    data class LoadTeam(val teamId: String) : TeamDetailUiIntent
    data class UpdateTabColor(val color: Long) : TeamDetailUiIntent
    data class ToggleFollow(val team: Team, val isFollowing: Boolean) : TeamDetailUiIntent
    data class LogTabEvent(val tab: String) : TeamDetailUiIntent
}

@HiltViewModel
class TeamDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val teamUseCase: TeamUseCase,
    private val matchUseCase: MatchUseCase,
    private val leagueUseCase: LeagueUseCase,
    private val favoriteUseCase: FavoriteUseCase,
    private val alertPreferenceUseCase: AlertPreferenceUseCase,
    private val standingUseCase: StandingUseCase,
    private val analyticsHelper: AnalyticsHelper,
    private val reviewPrompter: ReviewPrompter,
    private val analyticsManager: com.football.analytics.AnalyticsManager = com.football.analytics.AnalyticsManager(analyticsHelper),
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "TeamDetailViewModel unhandled coroutine exception")
    }

    private val _teamLeagueSeasons = MutableStateFlow<Leagues?>(null)
    val teamLeagueSeasons: Flow<Leagues?> get() = _teamLeagueSeasons

    private val _isFollowing = MutableStateFlow(false)
    val isTeamFollowing: Flow<Boolean> get() = _isFollowing

    var playersIdsConcat = ""
        private set

    private val _teamInfo = MutableStateFlow<Teams.Response?>(null)
    val teamInfo: Flow<Teams.Response?> get() = _teamInfo

    private val _teamTransfers = MutableStateFlow<Result<Transfers>?>(null)
    val teamTransfers: Flow<Result<Transfers>?> get() = _teamTransfers

    private val _teamPlayers = MutableStateFlow<Result<PlayerSquad>?>(null)
    val teamPlayers: Flow<Result<PlayerSquad>?> get() = _teamPlayers

    private val _tabColor = MutableStateFlow(0xFF4CAF50)
    val tabColor: Flow<Long> get() = _tabColor

    val teamDetailInfo = savedStateHandle.toRoute<TeamDetailRoute>()

    fun dispatch(intent: TeamDetailUiIntent) {
        when (intent) {
            is TeamDetailUiIntent.LoadTeam -> loadTeamLeagues(intent.teamId)
            is TeamDetailUiIntent.UpdateTabColor -> updateTabColor(intent.color)
            is TeamDetailUiIntent.ToggleFollow -> {
                if (intent.isFollowing) removeTeamToFollowing(intent.team) else addTeamToFollowing(intent.team)
            }
            is TeamDetailUiIntent.LogTabEvent -> logEvent(intent.tab)
        }
    }

    fun loadTeamInfo(teamId: String) {
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            teamUseCase.getTeamsById(
                TeamQuery(id = teamId.toIntOrNull())
            ).collectLatest { result ->
                if (result is Result.Success) {
                    _teamInfo.emit(result.data.response.firstOrNull())
                }
            }
        }
    }

    fun appendPlayerIds(players: List<Player?>?, maxItems: Int = 20) {
        playersIdsConcat = teamUseCase.formatPlayerIdsConcat(players, maxItems)
    }

    fun getStanding(league: Int, season: Int) = standingUseCase.getStandings(
        StandingQuery(
            leagueId = league,
            season = season
        )
    )

    fun updateTabColor(color: Long) {
        viewModelScope.launch(exceptionHandler) {
            _tabColor.emit(color)
        }
    }

    fun loadTeamLeagues(teamId: String) {
        loadTeamInfo(teamId)
        viewModelScope.launch(exceptionHandler) {
            leagueUseCase.getLeagues(
                LeagueQuery(teamId = teamId.toIntOrNull())
            ).collectLatest { result ->
                if (result is Result.Success) {
                    _teamLeagueSeasons.emit(result.data)
                }
            }
        }
    }

    private val _teamMatches = MutableStateFlow<TeamMatchesUiState>(TeamMatchesUiState.Loading)
    val teamMatches: StateFlow<TeamMatchesUiState> get() = _teamMatches

    /** The current season's fixtures, split into recent results and upcoming matches. */
    fun loadTeamMatches(teamId: String, retry: Boolean = false) {
        if (!retry && _teamMatches.value is TeamMatchesUiState.Success) return
        val id = teamId.toIntOrNull() ?: return run { _teamMatches.value = TeamMatchesUiState.Error }
        _teamMatches.value = TeamMatchesUiState.Loading
        viewModelScope.launch(Dispatchers.IO) {
            _teamMatches.value = try {
                val fixtures = matchUseCase.getTeamSeasonFixtures(id, ZoneId.systemDefault().toString(), Year.now().value)
                TeamMatchesUiState.Success(splitTeamMatches(fixtures))
            } catch (e: Exception) {
                Timber.e(e, "Team matches failed")
                TeamMatchesUiState.Error
            }
        }
    }

    fun getTeamStats(teamId: String, league: Int, season: Int) = teamUseCase.getTeamStats(
        TeamQuery(
            id = teamId.toIntOrNull(),
            leagueId = league,
            season = season
        )
    )

    fun getTeamTransfers(teamId: String) {
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            teamUseCase.getTeamTransfers(
                TransferQuery(team = teamId.toIntOrNull())
            ).collectLatest { result ->
                when (result) {
                    is Result.Error -> {
                        _teamTransfers.emit(Result.Error(result.exception))
                        _teamPlayers.emit(Result.Error(result.exception))
                    }
                    is Result.Loading -> {
                        _teamTransfers.emit(Result.Loading())
                        _teamPlayers.emit(Result.Loading())
                    }
                    is Result.Success -> {
                        _teamTransfers.emit(Result.Success(result.data.first))
                        _teamPlayers.emit(Result.Success(result.data.second))
                    }
                }
            }
        }
    }

    fun checkTeamFollowing(teamId: String) = viewModelScope.launch(exceptionHandler) {
        favoriteUseCase.isTeamFollowing(teamId).collectLatest {
            _isFollowing.emit(it?.id != null)
        }
    }

    fun logEvent(tab: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(
                    AnalyticsEvent.Param(
                        key = SCREEN_NAME,
                        "teams|${teamDetailInfo.teamId}|$tab|${teamDetailInfo.teamName}"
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

    fun addTeamToFollowing(team: Team) = viewModelScope.launch(exceptionHandler) {
        // The alert sheet opening now asks for notification permission, so the app-wide prompt stays away
        favoriteUseCase.markNotificationPromptShown()
        favoriteUseCase.addTeamToFavorite(team)
        _isFollowing.emit(true)
        logFavoriteAction()
        analyticsManager.trackFavoriteAdded(
            entityType = "team",
            entityId = team.id.toString(),
            entityName = team.name ?: "",
            sourceScreen = "team_detail"
        )
        reviewPrompter.tryPromptReview()
    }

    fun removeTeamToFollowing(team: Team) = viewModelScope.launch(exceptionHandler) {
        favoriteUseCase.removeTeamToFollowing(team)
        _isFollowing.emit(false)
        logFavoriteAction()
        analyticsManager.trackFavoriteRemoved(
            entityType = "team",
            entityId = team.id.toString(),
            entityName = team.name ?: ""
        )
    }

    // Match alerts for this team: the bell and the alert sheet
    val alertSelection: StateFlow<AlertSelection?> = alertPreferenceUseCase
        .observeSelection(AlertEntity.TEAM, teamDetailInfo.teamId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onAlertPresetSelected(presetId: String) = viewModelScope.launch(exceptionHandler) {
        alertPreferenceUseCase.selectPreset(AlertEntity.TEAM, teamDetailInfo.teamId, presetId)
        analyticsManager.trackNotificationSettingsChanged(alertType = "team:$presetId", isEnabled = presetId != AlertPresets.OFF)
    }

    fun onAlertKindToggled(kind: AlertKind) = viewModelScope.launch(exceptionHandler) {
        val selection = alertSelection.value ?: return@launch
        alertPreferenceUseCase.toggleKind(selection, kind)
        analyticsManager.trackNotificationSettingsChanged(alertType = "team:${kind.topic}", isEnabled = kind !in selection.kinds)
    }

    suspend fun getDetailAdUnit() = teamUseCase.getDetailAdUnit()
}