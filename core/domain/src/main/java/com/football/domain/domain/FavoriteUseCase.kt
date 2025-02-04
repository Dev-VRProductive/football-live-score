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
import javax.inject.Inject

class FavoriteUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository,
    private val dataStoreRepository: DataStoreRepository,
    private val fireStoreRepository: FireStoreRepository,
    @Dispatcher(NiaDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,

    ) {
    suspend fun addLeagueToFavorite(team: League) {
        fireStoreRepository.addFavLeague(team){
            CoroutineScope(ioDispatcher).launch {
                favoriteRepository.addLeagueToFavorite(team.toLeague(it))
            }

        }
    }

   suspend fun removeLeagueToFavorite(league: League) {
        fireStoreRepository.removeFavorite(league.id.toStringOrEmpty(), FireStoreFields.LEAGUES) { success ->
            if (success) {
                CoroutineScope(ioDispatcher).launch {
                    // 🔥 Instead of adding, actually REMOVE it from local database
                    favoriteRepository.removeLeagueToFavorite(league.toLeague(true))
                }
            }
        }
    }

    suspend fun isLeagueFavorite(teamId: String) = favoriteRepository.isLeagueFavorite(teamId)

    suspend fun addPlayerToFavorite(player: Player) {
        fireStoreRepository.addFavPlayer(player){
            CoroutineScope(ioDispatcher).launch {
                favoriteRepository.addPlayerToFavorite(player.toPlayer(it))
            }
        }
        FootballTopic.subscribePlayer(player.id.toStringOrEmpty())
    }

    suspend fun removePlayerToFavorite(player: Player) {
        fireStoreRepository.removeFavorite(player.id.toStringOrEmpty(), FireStoreFields.PLAYERS){
            CoroutineScope(ioDispatcher).launch {
                favoriteRepository.removePlayerToFavorite(player.toPlayer(it))
            }
        }
        FootballTopic.unSubscribePlayer(player.id.toStringOrEmpty())

    }

    suspend fun isPlayerFavorite(teamId: String) = favoriteRepository.isPlayerFavorite(teamId)

    suspend fun addTeamToFavorite(team: Team) {
        fireStoreRepository.addFavTeam(team){
            CoroutineScope(ioDispatcher).launch {
                favoriteRepository.addTeamToFavorite(team.toTeams(it))
            }
        }
        FootballTopic.subscribeTeam(team.id.toStringOrEmpty())

    }

    suspend fun removeTeamToFollowing(team: Team) {
        fireStoreRepository.removeFavorite(team.id.toStringOrEmpty(), FireStoreFields.TEAMS){
            CoroutineScope(ioDispatcher).launch {
                favoriteRepository.removeTeamToFavorite(team.toTeams(it))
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