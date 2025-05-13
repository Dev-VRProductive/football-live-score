package com.football.data.repository.following

import com.football.score.database.model.League
import com.football.score.database.model.Player
import com.football.score.database.model.Team
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    suspend fun addLeagueToFavorite(league: League)
    suspend fun removeLeagueToFavorite(league: League)
    suspend fun isLeagueFavorite(leagueId: String): Flow<League?>
    suspend fun addPlayerToFavorite(player: Player)
    suspend fun removePlayerToFavorite(player: Player)
    suspend fun isPlayerFavorite(playerId: String): Flow<Player?>
    suspend fun addTeamToFavorite(teams: Team)
    suspend fun removeTeamToFavorite(teams: Team)
    suspend fun isTeamFavorite(teamId: String): Flow<Team?>
    suspend fun getAllLeagues(): Flow<List<League>>
    suspend fun getAllPlayers(): Flow<List<Player>>
    suspend fun getAllTeams(): Flow<List<Team>>
}