package com.football.domain.repository

import com.football.model.League
import com.football.model.Player
import com.football.model.Team
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    suspend fun addLeagueToFavorite(league: League, isSynced: Boolean)
    suspend fun removeLeagueToFavorite(league: League)
    suspend fun isLeagueFavorite(leagueId: String): Flow<League?>
    suspend fun addPlayerToFavorite(player: Player, isSynced: Boolean)
    suspend fun removePlayerToFavorite(player: Player)
    suspend fun isPlayerFavorite(playerId: String): Flow<Player?>
    suspend fun addTeamToFavorite(teams: Team, isSynced: Boolean)
    suspend fun removeTeamToFavorite(teams: Team)
    suspend fun isTeamFavorite(teamId: String): Flow<Team?>
    suspend fun getAllLeagues(): Flow<List<League>>
    suspend fun getAllPlayers(): Flow<List<Player>>
    suspend fun getAllTeams(): Flow<List<Team>>
    suspend fun getFavoritesBootstrap(country: String? = null): com.football.model.FavoritesBootstrapResponse
}
