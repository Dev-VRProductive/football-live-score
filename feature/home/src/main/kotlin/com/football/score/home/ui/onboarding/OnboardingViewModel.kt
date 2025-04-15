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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val followingUseCase: FavoriteUseCase,
    private val leagueUseCase: LeagueUseCase,
    private val teamUseCase: TeamUseCase,
    private val playerUseCase: PlayerUseCase,
    private val coreUseCase: CoreUseCase,
    private val analyticsHelper: AnalyticsHelper,
    @Dispatcher(NiaDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val _leagues =
        MutableStateFlow<Result<Pair<List<ListItem>, List<ListItem>>>>(Result.Loading())
    val leagues: StateFlow<Result<Pair<List<ListItem>, List<ListItem>>>> = _leagues.asStateFlow()

    var location: Location = Location()

    private val _favoriteLeagues = MutableStateFlow<Set<String>>(emptySet())
    val favoriteLeagues: StateFlow<Set<String>> = _favoriteLeagues.asStateFlow()
    private val _followingLeagues =
        MutableStateFlow<List<com.football.score.database.model.League>>(emptyList())


    private val _favoriteTeams = MutableStateFlow<Set<String>>(emptySet())
    val favoriteTeams: StateFlow<Set<String>> = _favoriteTeams.asStateFlow()
    private val _followingTeams =
        MutableStateFlow<List<com.football.score.database.model.Team>>(emptyList())


    private val _favoritePlayers = MutableStateFlow<Set<String>>(emptySet())
    val favoritePlayers: StateFlow<Set<String>> = _favoritePlayers.asStateFlow()
    private val _followingPlayers =
        MutableStateFlow<List<com.football.score.database.model.Player>>(emptyList())


    private val _suggestedTeams = MutableStateFlow<Result<SuggestedTeams>>(Result.Loading())
    val suggestedTeams: StateFlow<Result<SuggestedTeams>> = _suggestedTeams.asStateFlow()

    private val _suggestedPlayers = MutableStateFlow<Result<SuggestedPlayers>>(Result.Loading())
    val suggestedPlayers: StateFlow<Result<SuggestedPlayers>> = _suggestedPlayers.asStateFlow()

    init {
        viewModelScope.launch(ioDispatcher) {
            followingUseCase.getAllLeagues().collect { leagues ->
                _favoriteLeagues.value = leagues.map { it.id.toStringOrEmpty() }.toSet()
                _followingLeagues.value = leagues
            }

            followingUseCase.getAllTeams().collect { team ->
                _favoriteTeams.value = team.map { it.id.toStringOrEmpty() }.toSet()
                _followingTeams.value = team
            }
            followingUseCase.getAllPlayers().collect { player ->
                _favoritePlayers.value = player.map { it.id.toStringOrEmpty() }.toSet()
                _followingPlayers.value = player
            }


        }


    }

    fun getLocation() {
        viewModelScope.launch(ioDispatcher) {
            var currentCountry = coreUseCase.getLocaleCountry()
            if (currentCountry.isEmpty()) currentCountry = "Brazil"
            location.apply {
                countryFullName = currentCountry
            }

        }
    }

    fun removeLeagueFromFollowing(league: League) {
        viewModelScope.launch {
            followingUseCase.removeLeagueToFavorite(league)

            delay(100) // 🔥 Allow Firestore time to update before reloading

            followingUseCase.getAllLeagues().collectLatest { leagues ->
                _favoriteLeagues.value = leagues.map { it.id.toStringOrEmpty() }.toSet()
                _followingLeagues.value = leagues
            }
        }
    }

    fun removeTeamFromFollowing(team: Team) {
        viewModelScope.launch {
            followingUseCase.removeTeamToFollowing(team)

            delay(100) // 🔥 Allow Firestore time to update before reloading

            followingUseCase.getAllTeams().collectLatest { team ->
                _favoriteTeams.value = team.map { it.id.toStringOrEmpty() }.toSet()
                _followingTeams.value = team
            }
        }
    }

    fun removePlayerFromFollowing(player: Player) {
        viewModelScope.launch {
            followingUseCase.removePlayerToFavorite(player)

            delay(100) // 🔥 Allow Firestore time to update before reloading

            followingUseCase.getAllPlayers().collectLatest { player ->
                _favoritePlayers.value = player.map { it.id.toStringOrEmpty() }.toSet()
                _followingPlayers.value = player
            }
        }
    }

    fun addLeagueToFollowing(team: League) = viewModelScope.launch {
        followingUseCase.addLeagueToFavorite(team)
    }

    fun fetchLeagues() {
        viewModelScope.launch {
            leagueUseCase.getLeaguesData().collectLatest { result ->
                _leagues.value = result
            }
        }
    }

    fun checkLeagueFavorite(leagueId: String) {
        viewModelScope.launch(ioDispatcher) {
            followingUseCase.isLeagueFavorite(leagueId).collectLatest { favoriteLeague ->
                val updatedFavorites = _favoriteLeagues.value.toMutableSet()
                if (favoriteLeague?.id != null) {
                    updatedFavorites.add(favoriteLeague.id.toStringOrEmpty())
                } else {
                    updatedFavorites.remove(leagueId)
                }
                _favoriteLeagues.value = updatedFavorites // ✅ Directly update value
            }
        }
    }

    fun checkTeamFavorite(teamId: String) {
        viewModelScope.launch(ioDispatcher) {
            followingUseCase.isTeamFollowing(teamId).collectLatest { favorite ->
                val updatedFavorites = _favoriteTeams.value.toMutableSet()
                if (favorite?.id != null) {
                    updatedFavorites.add(favorite.id.toStringOrEmpty())
                } else {
                    updatedFavorites.remove(teamId)
                }
                _favoriteTeams.value = updatedFavorites // ✅ Directly update value
            }
        }
    }

    fun checkPlayerFavorite(playerId: String) {
        viewModelScope.launch(ioDispatcher) {
            followingUseCase.isPlayerFavorite(playerId).collectLatest { favorite ->
                val updatedFavorites = _favoritePlayers.value.toMutableSet()
                if (favorite?.id != null) {
                    updatedFavorites.add(favorite.id.toStringOrEmpty())
                } else {
                    updatedFavorites.remove(playerId)
                }
                _favoritePlayers.value = updatedFavorites // ✅ Directly update value
            }
        }
    }

    fun addTeamToFollowing(team: Team) = viewModelScope.launch {
        followingUseCase.addTeamToFavorite(team)
    }

    fun addPlayerToFollowing(player: Player) = viewModelScope.launch {
        followingUseCase.addPlayerToFavorite(player)
    }

    fun getCurrentTeams(searchQuery: String): Flow<Result<Teams>> =
        teamUseCase.getCountryTeams(searchQuery, location.countryFullName)

    fun getSuggestedTeams() {
        viewModelScope.launch(ioDispatcher) {
            teamUseCase.getSuggestedTeams().collectLatest {
                _suggestedTeams.emit(it)
            }
        }
    }

    fun getSuggestedPlayers() {
        viewModelScope.launch(ioDispatcher) {
            playerUseCase.getSuggestedPlayers().collectLatest {
                _suggestedPlayers.emit(it)
            }
        }
    }

    fun onboardingCompleted() = viewModelScope.launch {
        followingUseCase.onBoardingCompleted()
    }

    fun logEventForSkipForOnboarding() {

        viewModelScope.launch(Dispatchers.IO) {
            val totalFavTeams = (followingUseCase.getAllTeams().firstOrNull() ?: emptyList()).size
            val totalFavLeagues = (followingUseCase.getAllLeagues().firstOrNull() ?: emptyList()).size
            val totalFavPlayers = (followingUseCase.getAllTeams().firstOrNull() ?: emptyList()).size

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