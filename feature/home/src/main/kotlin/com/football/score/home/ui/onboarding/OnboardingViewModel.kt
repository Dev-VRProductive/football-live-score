package com.football.score.home.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.common.extensions.toStringOrEmpty
import com.football.common.network.Dispatcher
import com.football.common.network.NiaDispatchers
import com.football.common.result.Result
import com.football.domain.domain.CoreUseCase
import com.football.domain.domain.FavoriteUseCase
import com.football.domain.domain.LeagueUseCase
import com.football.domain.domain.PlayerUseCase
import com.football.domain.domain.TeamUseCase
import com.football.model.FavoritesBootstrapResponse
import com.football.model.League
import com.football.model.ListItem
import com.football.model.Location
import com.football.model.Player
import com.football.model.SuggestedPlayers
import com.football.model.SuggestedTeams
import com.football.model.Team
import com.football.model.Teams
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface OnboardingUiIntent {
    data class Bootstrap(val force: Boolean = false) : OnboardingUiIntent
    data class AddLeague(val league: League) : OnboardingUiIntent
    data class RemoveLeague(val league: League) : OnboardingUiIntent
    data class AddTeam(val team: Team) : OnboardingUiIntent
    data class RemoveTeam(val team: Team) : OnboardingUiIntent
    data class AddPlayer(val player: Player) : OnboardingUiIntent
    data class RemovePlayer(val player: Player) : OnboardingUiIntent
    data object CompleteOnboarding : OnboardingUiIntent
    data object SkipOnboarding : OnboardingUiIntent
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val followingUseCase: FavoriteUseCase,
    private val leagueUseCase: LeagueUseCase,
    private val teamUseCase: TeamUseCase,
    private val playerUseCase: PlayerUseCase,
    private val coreUseCase: CoreUseCase,
    private val analyticsHelper: AnalyticsHelper,
    @param:Dispatcher(NiaDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "OnboardingViewModel unhandled coroutine exception")
    }

    private val _leagues =
        MutableStateFlow<Result<Pair<List<ListItem>, List<ListItem>>>>(Result.Loading())
    val leagues: StateFlow<Result<Pair<List<ListItem>, List<ListItem>>>> = _leagues.asStateFlow()

    val teamsCountry: StateFlow<String?> = leagues
        .map { result -> (result as? Result.Success)?.data?.second?.let(leagueUseCase::apiCountryName) }
        .flowOn(ioDispatcher)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val initialCountry: String = coreUseCase.getLocaleCountry().ifEmpty { "Brazil" }
    var location: Location = Location(countryFullName = initialCountry)

    private val _userCountry = MutableStateFlow(initialCountry)
    val userCountry: StateFlow<String> = _userCountry.asStateFlow()

    private val _favoriteLeagues = MutableStateFlow<Set<String>>(emptySet())
    val favoriteLeagues: StateFlow<Set<String>> = _favoriteLeagues.asStateFlow()
    private val _followingLeagues = MutableStateFlow<List<League>>(emptyList())

    private val _favoriteTeams = MutableStateFlow<Set<String>>(emptySet())
    val favoriteTeams: StateFlow<Set<String>> = _favoriteTeams.asStateFlow()
    private val _followingTeams = MutableStateFlow<List<Team>>(emptyList())

    private val _favoritePlayers = MutableStateFlow<Set<String>>(emptySet())
    val favoritePlayers: StateFlow<Set<String>> = _favoritePlayers.asStateFlow()
    private val _followingPlayers = MutableStateFlow<List<Player>>(emptyList())

    private val _suggestedTeams = MutableStateFlow<Result<SuggestedTeams>>(Result.Loading())
    val suggestedTeams: StateFlow<Result<SuggestedTeams>> = _suggestedTeams.asStateFlow()

    private val _suggestedPlayers = MutableStateFlow<Result<SuggestedPlayers>>(Result.Loading())
    val suggestedPlayers: StateFlow<Result<SuggestedPlayers>> = _suggestedPlayers.asStateFlow()

    private var hasBootstrapped = false
    private val _bootstrapData = MutableStateFlow<FavoritesBootstrapResponse?>(null)
    val bootstrapData: StateFlow<FavoritesBootstrapResponse?> = _bootstrapData.asStateFlow()

    init {
        bootstrapFavorites()
        observeFollowingData()
    }

    private fun observeFollowingData() {
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            followingUseCase.getAllLeagues().collect { leagues ->
                _favoriteLeagues.value = leagues.map { it.id.toStringOrEmpty() }.toSet()
                _followingLeagues.value = leagues
            }
        }
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            followingUseCase.getAllTeams().collect { team ->
                _favoriteTeams.value = team.map { it.id.toStringOrEmpty() }.toSet()
                _followingTeams.value = team
            }
        }
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            followingUseCase.getAllPlayers().collect { player ->
                _favoritePlayers.value = player.map { it.id.toStringOrEmpty() }.toSet()
                _followingPlayers.value = player
            }
        }
    }

    fun dispatch(intent: OnboardingUiIntent) {
        when (intent) {
            is OnboardingUiIntent.Bootstrap -> bootstrapFavorites(intent.force)
            is OnboardingUiIntent.AddLeague -> addLeagueToFollowing(intent.league)
            is OnboardingUiIntent.RemoveLeague -> removeLeagueFromFollowing(intent.league)
            is OnboardingUiIntent.AddTeam -> addTeamToFollowing(intent.team)
            is OnboardingUiIntent.RemoveTeam -> removeTeamFromFollowing(intent.team)
            is OnboardingUiIntent.AddPlayer -> addPlayerToFollowing(intent.player)
            is OnboardingUiIntent.RemovePlayer -> removePlayerFromFollowing(intent.player)
            is OnboardingUiIntent.CompleteOnboarding -> onboardingCompleted()
            is OnboardingUiIntent.SkipOnboarding -> logEventForSkipForOnboarding()
        }
    }

    fun bootstrapFavorites(force: Boolean = false) {
        if (hasBootstrapped && !force && _bootstrapData.value != null) return
        hasBootstrapped = true
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            val result = followingUseCase.applyBootstrapDefaults(null)
            if (result is Result.Success) {
                _bootstrapData.value = result.data
                val countryName = result.data.countryName
                if (countryName.isNotEmpty()) {
                    location.countryFullName = countryName
                    _userCountry.value = countryName
                }
                if (result.data.teams.isNotEmpty()) {
                    val bootstrapTeamsList = result.data.teams.map { it.toTeam(countryName) }
                    val current = (_suggestedTeams.value as? Result.Success)?.data?.teams.orEmpty().filterNotNull()
                    val merged = teamUseCase.mergeSuggestedTeams(bootstrapTeamsList, current)
                    _suggestedTeams.emit(Result.Success(SuggestedTeams(merged)))
                }
            } else if (result is Result.Error) {
                Timber.e(result.exception, "bootstrapFavorites failed")
            }
        }
    }

    fun getLocation() {
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            val resolved = coreUseCase.resolveOnboardingCountry(_bootstrapData.value?.countryName)
            if (resolved.isNotEmpty()) {
                location.countryFullName = resolved
                _userCountry.value = resolved
            }
        }
    }

    fun removeLeagueFromFollowing(league: League) {
        viewModelScope.launch(exceptionHandler) {
            followingUseCase.removeLeagueToFavorite(league)
        }
    }

    fun removeTeamFromFollowing(team: Team) {
        viewModelScope.launch(exceptionHandler) {
            followingUseCase.removeTeamToFollowing(team)
        }
    }

    fun removePlayerFromFollowing(player: Player) {
        viewModelScope.launch(exceptionHandler) {
            followingUseCase.removePlayerToFavorite(player)
        }
    }

    fun addLeagueToFollowing(team: League) = viewModelScope.launch(exceptionHandler) {
        followingUseCase.addLeagueToFavorite(team)
    }

    fun fetchLeagues() {
        viewModelScope.launch(exceptionHandler) {
            leagueUseCase.getLeaguesData().collectLatest { result ->
                _leagues.value = result
            }
        }
    }

    fun addTeamToFollowing(team: Team) = viewModelScope.launch(exceptionHandler) {
        followingUseCase.addTeamToFavorite(team)
    }

    fun addPlayerToFollowing(player: Player) = viewModelScope.launch(exceptionHandler) {
        followingUseCase.addPlayerToFavorite(player)
    }

    fun getCountryTeams(apiCountry: String?): Flow<Result<Teams>> =
        teamUseCase.getTeamsByCountry(apiCountry ?: _userCountry.value)

    fun searchTeams(query: String): Flow<Result<Teams>> = teamUseCase.searchTeams(query)

    fun getSuggestedTeams() {
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            teamUseCase.getSuggestedTeams().collectLatest { result ->
                if (result is Result.Success) {
                    val bootstrapTeamsList = _bootstrapData.value?.teams.orEmpty().map {
                        it.toTeam(_bootstrapData.value?.countryName)
                    }
                    val networkTeams = result.data.teams.filterNotNull()
                    val merged = teamUseCase.mergeSuggestedTeams(bootstrapTeamsList, networkTeams)
                    _suggestedTeams.emit(Result.Success(SuggestedTeams(merged)))
                } else {
                    _suggestedTeams.emit(result)
                }
            }
        }
    }

    fun getSuggestedPlayers() {
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            playerUseCase.getSuggestedPlayers().collectLatest {
                _suggestedPlayers.emit(it)
            }
        }
    }

    fun onboardingCompleted() = viewModelScope.launch(exceptionHandler) {
        followingUseCase.onBoardingCompleted()
    }

    fun logEventForSkipForOnboarding() {
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            val totalFavTeams = (followingUseCase.getAllTeams().firstOrNull() ?: emptyList()).size
            val totalFavLeagues =
                (followingUseCase.getAllLeagues().firstOrNull() ?: emptyList()).size
            val totalFavPlayers =
                (followingUseCase.getAllPlayers().firstOrNull() ?: emptyList()).size

            val selectedFavs = mutableListOf<String>().apply {
                if (totalFavLeagues > 0) add("leagues")
                if (totalFavPlayers > 0) add("players")
                if (totalFavTeams > 0) add("teams")
            }
            val favItems = selectedFavs.joinToString(", ")

            analyticsHelper.logEvent(
                AnalyticsEvent(
                    AnalyticsEvent.Types.COMMON_ACTION,
                    listOf(
                        AnalyticsEvent.Param(
                            key = AnalyticsEvent.ParamKeys.ACTION,
                            AnalyticsEvent.Action.SKIP_ONBOARDING
                        ), AnalyticsEvent.Param(
                            key = AnalyticsEvent.ParamKeys.FAV_ITEMS,
                            favItems
                        )
                    )
                )
            )
        }
    }
}