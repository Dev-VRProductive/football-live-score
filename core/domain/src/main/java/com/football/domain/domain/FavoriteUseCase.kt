package com.football.domain.domain

import com.football.common.FireStoreFields
import com.football.common.extensions.toStringOrEmpty
import com.football.common.network.Dispatcher
import com.football.common.network.NiaDispatchers
import com.football.domain.repository.DataStoreRepository
import com.football.domain.repository.FavoriteRepository
import com.football.domain.repository.FireStoreRepository
import com.football.domain.repository.TopicRepository
import com.football.model.League
import com.football.model.Player
import com.football.model.Team
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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

        fireStoreRepository.addFavLeague(league) { success ->
            if (success) {
                CoroutineScope(ioDispatcher).launch {
                    favoriteRepository.addLeagueToFavorite(league, true) // Update sync status
                }
            }
        }
        topicRepository.subscribeToLeague(league.id.toStringOrEmpty())

    }


    suspend fun removeLeagueToFavorite(league: League) = withContext(ioDispatcher) {
        favoriteRepository.removeLeagueToFavorite(league) // Remove from local DB

        fireStoreRepository.removeFavorite(
            league.id.toStringOrEmpty(),
            FireStoreFields.LEAGUES
        ) { success ->
            if (success) {

            }
        }
        topicRepository.unsubscribeFromLeague(league.id.toStringOrEmpty())

    }

    suspend fun isLeagueFavorite(leagueId: String) = favoriteRepository.isLeagueFavorite(leagueId)

    suspend fun addPlayerToFavorite(player: Player) = withContext(ioDispatcher) {
        favoriteRepository.addPlayerToFavorite(player, false) // Add locally first

        fireStoreRepository.addFavPlayer(player) { success ->
            if (success) {
                CoroutineScope(ioDispatcher).launch {
                    favoriteRepository.addPlayerToFavorite(player, true) // Update sync status
                }
            }
        }
        topicRepository.subscribeToPlayer(player.id.toStringOrEmpty())
    }

    suspend fun removePlayerToFavorite(player: Player) = withContext(ioDispatcher) {
        favoriteRepository.removePlayerToFavorite(player) // Remove from local DB

        fireStoreRepository.removeFavorite(
            player.id.toStringOrEmpty(),
            FireStoreFields.PLAYERS
        ) { success ->
            if (success) {

            }
        }
        topicRepository.unsubscribeFromPlayer(player.id.toStringOrEmpty())
    }

    suspend fun isPlayerFavorite(playerId: String) = favoriteRepository.isPlayerFavorite(playerId)

    suspend fun addTeamToFavorite(team: Team) = withContext(ioDispatcher) {
        favoriteRepository.addTeamToFavorite(team, false) // Add locally first
        topicRepository.subscribeToTeam(team.id.toStringOrEmpty())
        fireStoreRepository.addFavTeam(team) { success ->
            if (success) {
                CoroutineScope(ioDispatcher).launch {
                    favoriteRepository.addTeamToFavorite(team, true) // Update sync status
                }
            }
        }
    }

    suspend fun removeTeamToFollowing(team: Team) = withContext(ioDispatcher) {
        favoriteRepository.removeTeamToFavorite(team) // Remove from local DB

        fireStoreRepository.removeFavorite(
            team.id.toStringOrEmpty(),
            FireStoreFields.TEAMS
        ) { success ->
            if (success) {
            }
        }
        topicRepository.unsubscribeFromTeam(team.id.toStringOrEmpty())
    }


    suspend fun isTeamFollowing(teamId: String) = favoriteRepository.isTeamFavorite(teamId)

    suspend fun getAllLeagues() = favoriteRepository.getAllLeagues()
    suspend fun getAllTeams() = favoriteRepository.getAllTeams()
    suspend fun getAllPlayers() = favoriteRepository.getAllPlayers()

    suspend fun onBoardingCompleted() = dataStoreRepository.onBoardingCompleted()
}