package com.football.domain.domain

import com.football.common.extensions.toLeague
import com.football.common.extensions.toPlayer
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toTeams
import com.football.common.network.Dispatcher
import com.football.common.network.NiaDispatchers
import com.football.data.firestore.FireStoreFields
import com.football.data.messaging.FootballTopic
import com.football.data.repository.datastore.DataStoreRepository
import com.football.data.repository.firestore.FireStoreRepository
import com.football.data.repository.following.FavoriteRepository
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
    @Dispatcher(NiaDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) {


    suspend fun addLeagueToFavorite(league: League) = withContext(ioDispatcher) {
        val localLeague = league
        favoriteRepository.addLeagueToFavorite(localLeague.toLeague(false)) // Add locally with sync false

        fireStoreRepository.addFavLeague(league) { success ->
            if (success) {
                CoroutineScope(ioDispatcher).launch {
                    favoriteRepository.addLeagueToFavorite(league.toLeague(true)) // Update sync status
                }
            }
        }
        FootballTopic.subscribeLeague(league.id.toStringOrEmpty())

    }


    suspend fun removeLeagueToFavorite(league: League) = withContext(ioDispatcher) {
        favoriteRepository.removeLeagueToFavorite(league.toLeague(true)) // Remove from local DB

        fireStoreRepository.removeFavorite(
            league.id.toStringOrEmpty(),
            FireStoreFields.LEAGUES
        ) { success ->
            if (success) {

            }
        }
        FootballTopic.unSubscribeLeague(league.id.toStringOrEmpty())

    }

    suspend fun isLeagueFavorite(leagueId: String) = favoriteRepository.isLeagueFavorite(leagueId)

    suspend fun addPlayerToFavorite(player: Player) = withContext(ioDispatcher) {
        val localPlayer = player
        favoriteRepository.addPlayerToFavorite(localPlayer.toPlayer(false)) // Add locally first

        fireStoreRepository.addFavPlayer(player) { success ->
            if (success) {
                CoroutineScope(ioDispatcher).launch {
                    favoriteRepository.addPlayerToFavorite(player.toPlayer(true)) // Update sync status
                }
            }
        }
        FootballTopic.subscribePlayer(player.id.toStringOrEmpty())
    }

    suspend fun removePlayerToFavorite(player: Player) = withContext(ioDispatcher) {
        favoriteRepository.removePlayerToFavorite(player.toPlayer(true)) // Remove from local DB

        fireStoreRepository.removeFavorite(
            player.id.toStringOrEmpty(),
            FireStoreFields.PLAYERS
        ) { success ->
            if (success) {

            }
        }
        FootballTopic.unSubscribePlayer(player.id.toStringOrEmpty())
    }

    suspend fun isPlayerFavorite(playerId: String) = favoriteRepository.isPlayerFavorite(playerId)

    suspend fun addTeamToFavorite(team: Team) = withContext(ioDispatcher) {
        val localTeam = team
        favoriteRepository.addTeamToFavorite(localTeam.toTeams(false)) // Add locally first
        FootballTopic.subscribeTeam(team.id.toStringOrEmpty())
        fireStoreRepository.addFavTeam(team) { success ->
            if (success) {
                CoroutineScope(ioDispatcher).launch {
                    favoriteRepository.addTeamToFavorite(team.toTeams(true)) // Update sync status
                }
            }
        }
    }

    suspend fun removeTeamToFollowing(team: Team) = withContext(ioDispatcher) {
        favoriteRepository.removeTeamToFavorite(team.toTeams(true)) // Remove from local DB

        fireStoreRepository.removeFavorite(
            team.id.toStringOrEmpty(),
            FireStoreFields.TEAMS
        ) { success ->
            if (success) {
            }
        }
        FootballTopic.unSubscribeTeam(team.id.toStringOrEmpty())
    }


    suspend fun isTeamFollowing(teamId: String) = favoriteRepository.isTeamFavorite(teamId)

    suspend fun getAllLeagues() = favoriteRepository.getAllLeagues()
    suspend fun getAllTeams() = favoriteRepository.getAllTeams()
    suspend fun getAllPlayers() = favoriteRepository.getAllPlayers()

    suspend fun onBoardingCompleted() = dataStoreRepository.onBoardingCompleted()
}