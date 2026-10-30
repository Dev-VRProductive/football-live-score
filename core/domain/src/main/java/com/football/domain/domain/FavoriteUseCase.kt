package com.football.domain.domain

import com.football.common.FireStoreFields
import com.football.common.extensions.toStringOrEmpty
import com.football.common.network.Dispatcher
import com.football.common.network.NiaDispatchers
import com.football.domain.repository.DataStoreRepository
import com.football.domain.repository.FavoriteRepository
import com.football.domain.repository.FireStoreRepository
import com.football.domain.repository.TopicRepository
import com.football.common.result.Result
import com.football.model.FavoritesBootstrapResponse
import com.football.model.League
import com.football.model.Player
import com.football.model.Team
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.football.datastore.keys.PreferencesKeys
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class FavoriteUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository,
    private val dataStoreRepository: DataStoreRepository,
    private val fireStoreRepository: FireStoreRepository,
    private val topicRepository: TopicRepository,
    @Dispatcher(NiaDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) {


    suspend fun addLeagueToFavorite(league: League) = withContext(ioDispatcher) {
        favoriteRepository.addLeagueToFavorite(league, false) // Add locally with sync false

        CoroutineScope(ioDispatcher).launch {
            fireStoreRepository.addFavLeague(league) { success ->
                if (success) {
                    CoroutineScope(ioDispatcher).launch {
                        favoriteRepository.addLeagueToFavorite(league, true) // Update sync status
                    }
                }
            }
        }
        topicRepository.subscribeToLeague(league.id.toStringOrEmpty())
    }


    suspend fun removeLeagueToFavorite(league: League) = withContext(ioDispatcher) {
        favoriteRepository.removeLeagueToFavorite(league) // Remove from local DB

        CoroutineScope(ioDispatcher).launch {
            fireStoreRepository.removeFavorite(
                league.id.toStringOrEmpty(),
                FireStoreFields.LEAGUES
            ) { success ->
                if (success) {

                }
            }
        }
        topicRepository.unsubscribeFromLeague(league.id.toStringOrEmpty())
    }

    suspend fun isLeagueFavorite(leagueId: String) = favoriteRepository.isLeagueFavorite(leagueId)

    suspend fun addPlayerToFavorite(player: Player) = withContext(ioDispatcher) {
        favoriteRepository.addPlayerToFavorite(player, false) // Add locally first

        CoroutineScope(ioDispatcher).launch {
            fireStoreRepository.addFavPlayer(player) { success ->
                if (success) {
                    CoroutineScope(ioDispatcher).launch {
                        favoriteRepository.addPlayerToFavorite(player, true) // Update sync status
                    }
                }
            }
        }
        topicRepository.subscribeToPlayer(player.id.toStringOrEmpty())
    }

    suspend fun removePlayerToFavorite(player: Player) = withContext(ioDispatcher) {
        favoriteRepository.removePlayerToFavorite(player) // Remove from local DB

        CoroutineScope(ioDispatcher).launch {
            fireStoreRepository.removeFavorite(
                player.id.toStringOrEmpty(),
                FireStoreFields.PLAYERS
            ) { success ->
                if (success) {

                }
            }
        }
        topicRepository.unsubscribeFromPlayer(player.id.toStringOrEmpty())
    }

    suspend fun isPlayerFavorite(playerId: String) = favoriteRepository.isPlayerFavorite(playerId)

    suspend fun addTeamToFavorite(team: Team) = withContext(ioDispatcher) {
        favoriteRepository.addTeamToFavorite(team, false) // Add locally first
        topicRepository.subscribeToTeam(team.id.toStringOrEmpty())
        CoroutineScope(ioDispatcher).launch {
            fireStoreRepository.addFavTeam(team) { success ->
                if (success) {
                    CoroutineScope(ioDispatcher).launch {
                        favoriteRepository.addTeamToFavorite(team, true) // Update sync status
                    }
                }
            }
        }
    }

    suspend fun removeTeamToFollowing(team: Team) = withContext(ioDispatcher) {
        favoriteRepository.removeTeamToFavorite(team) // Remove from local DB

        CoroutineScope(ioDispatcher).launch {
            fireStoreRepository.removeFavorite(
                team.id.toStringOrEmpty(),
                FireStoreFields.TEAMS
            ) { success ->
            }
        }
        topicRepository.unsubscribeFromTeam(team.id.toStringOrEmpty())
    }


    suspend fun isTeamFollowing(teamId: String) = favoriteRepository.isTeamFavorite(teamId)

    suspend fun getAllLeagues() = favoriteRepository.getAllLeagues()
    suspend fun getAllTeams() = favoriteRepository.getAllTeams()
    suspend fun getAllPlayers() = favoriteRepository.getAllPlayers()

    suspend fun onBoardingCompleted() = dataStoreRepository.onBoardingCompleted()

    suspend fun getFavoritesBootstrap(country: String? = null) = withContext(ioDispatcher) {
        favoriteRepository.getFavoritesBootstrap(country)
    }

    suspend fun applyBootstrapDefaults(country: String? = null): Result<FavoritesBootstrapResponse> = withContext(ioDispatcher) {
        try {
            val bootstrap = favoriteRepository.getFavoritesBootstrap(country)

            // Mark default leagues as favorite
            val defaultLeagues = bootstrap.leagues.filter {
                it.isDefaultFavorite || bootstrap.defaultFavoriteLeagueIds.contains(it.id)
            }
            for (bootstrapLeague in defaultLeagues) {
                addLeagueToFavorite(bootstrapLeague.toLeague(bootstrap.countryName))
            }

            // Mark default teams as favorite
            val defaultTeams = bootstrap.teams.filter {
                it.isDefaultFavorite || bootstrap.defaultFavoriteTeamIds.contains(it.id)
            }
            for (bootstrapTeam in defaultTeams) {
                addTeamToFavorite(bootstrapTeam.toTeam(bootstrap.countryName))
            }

            // Onboarding and the launch-time worker both land here, so neither applies it twice
            dataStoreRepository.setValue(PreferencesKeys.FAVORITES_BOOTSTRAP_APPLIED, true.toString())
            Result.Success(bootstrap)
        } catch (e: Exception) {
            timber.log.Timber.e(e, "FavoriteUseCase.applyBootstrapDefaults failed")
            Result.Error(e)
        }
    }

    /** Whether the bootstrap defaults were already followed on this install. */
    suspend fun isBootstrapApplied(): Boolean =
        dataStoreRepository.getString(PreferencesKeys.FAVORITES_BOOTSTRAP_APPLIED).first() == true.toString()

    fun getNotificationPromptSubject(): Flow<String?> = combine(
        flow { emitAll(favoriteRepository.getAllTeams()) },
        flow { emitAll(favoriteRepository.getAllLeagues()) },
        flow { emitAll(favoriteRepository.getAllPlayers()) },
        flow { emitAll(dataStoreRepository.getString(PreferencesKeys.NOTIFICATION_PROMPT_SHOWN)) },
    ) { teams, leagues, players, promptShown ->
        if (promptShown.toBoolean()) {
            null
        } else {
            teams.firstNotNullOfOrNull { it.name?.takeIf(String::isNotBlank) }
                ?: leagues.firstNotNullOfOrNull { it.name?.takeIf(String::isNotBlank) }
                ?: players.firstNotNullOfOrNull { it.name?.takeIf(String::isNotBlank) }
        }
    }

    suspend fun markNotificationPromptShown() {
        dataStoreRepository.setValue(PreferencesKeys.NOTIFICATION_PROMPT_SHOWN, true.toString())
    }

    suspend fun isNotificationEventTriggered(): Flow<Boolean> =
        dataStoreRepository.isNotificationEventTriggered()

    suspend fun markNotificationEventTriggered() {
        dataStoreRepository.notificationEventTriggered()
    }
}