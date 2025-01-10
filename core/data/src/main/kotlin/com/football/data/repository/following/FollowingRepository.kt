package com.football.data.repository.following

import com.football.score.database.model.League
import com.football.score.database.model.Player
import com.football.score.database.model.Team
import kotlinx.coroutines.flow.Flow

interface FollowingRepository {
    suspend fun addLeagueToFollowing(league: League)
    suspend fun removeLeagueToFollowing(league: League)
    suspend fun isLeagueFollowing(leagueId: String): Flow<League?>
    suspend fun addPlayerToFollowing(player: Player)
    suspend fun removePlayerToFollowing(player: Player)
    suspend fun isPlayerFollowing(playerId: String): Flow<Player>
    suspend fun addTeamToFollowing(teams: Team)
    suspend fun removeTeamToFollowing(teams: Team)
    suspend fun isTeamFollowing(teamId: String): Flow<Team?>
    suspend fun getAllLeagues(): Flow<List<League>>
    suspend fun getAllPlayers(): Flow<List<Player>>
    suspend fun getAllTeams(): Flow<List<Team>>
}