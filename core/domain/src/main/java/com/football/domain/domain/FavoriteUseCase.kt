package com.football.domain.domain

import com.football.common.extensions.toLeague
import com.football.common.extensions.toPlayer
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toTeams
import com.football.data.firestore.FireStoreFields
import com.football.data.repository.datastore.DataStoreRepository
import com.football.data.repository.firestore.FireStoreRepository
import com.football.data.repository.following.FavoriteRepository
import com.football.model.League
import com.football.model.Player
import com.football.model.Team
import javax.inject.Inject

class FavoriteUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository,
    private val dataStoreRepository: DataStoreRepository,
    private val fireStoreRepository: FireStoreRepository
) {
    suspend fun addLeagueToFavorite(team: League) {
        fireStoreRepository.addFavorite(team.id.toStringOrEmpty(), FireStoreFields.LEAGUES)
        favoriteRepository.addLeagueToFavorite(team.toLeague())
    }

    suspend fun removeLeagueToFavorite(team: League) {
        fireStoreRepository.removeFavorite(team.id.toStringOrEmpty(), FireStoreFields.LEAGUES)
        favoriteRepository.removeLeagueToFavorite(team.toLeague())

    }

    suspend fun isLeagueFavorite(teamId: String) = favoriteRepository.isLeagueFavorite(teamId)

    suspend fun addPlayerToFavorite(team: Player) {
        fireStoreRepository.addFavorite(team.id.toStringOrEmpty(), FireStoreFields.PLAYERS)
        favoriteRepository.addPlayerToFavorite(team.toPlayer())
    }

    suspend fun removePlayerToFavorite(team: Player) {
        fireStoreRepository.removeFavorite(team.id.toStringOrEmpty(), FireStoreFields.PLAYERS)
        favoriteRepository.removePlayerToFavorite(team.toPlayer())

    }

    suspend fun isPlayerFavorite(teamId: String) = favoriteRepository.isPlayerFavorite(teamId)

    suspend fun addTeamToFavorite(team: Team) {
        fireStoreRepository.addFavorite(team.id.toStringOrEmpty(), FireStoreFields.TEAMS)
        favoriteRepository.addTeamToFavorite(team.toTeams())

    }

    suspend fun removeTeamToFollowing(team: Team) {
        fireStoreRepository.removeFavorite(team.id.toStringOrEmpty(), FireStoreFields.TEAMS)
        favoriteRepository.removeTeamToFavorite(team.toTeams())
    }

    suspend fun isTeamFollowing(teamId: String) = favoriteRepository.isTeamFavorite(teamId)

    suspend fun getAllLeagues() = favoriteRepository.getAllLeagues()
    suspend fun getAllTeams() = favoriteRepository.getAllTeams()
    suspend fun getAllPlayers() = favoriteRepository.getAllPlayers()

    suspend fun onBoardingCompleted() = dataStoreRepository.onBoardingCompleted()
}