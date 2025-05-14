package com.football.data.repository.following

import com.football.score.database.FootKickDatabase
import com.football.score.database.model.League
import com.football.score.database.model.Player
import com.football.score.database.model.Team
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class FavoriteRepositoryImp @Inject constructor(private val footKickDatabase: FootKickDatabase) :
    FavoriteRepository {
    override suspend fun addLeagueToFavorite(league: League) {
        footKickDatabase.leagueDao().insertLeague(league)
    }

    override suspend fun removeLeagueToFavorite(league: League) {
        footKickDatabase.leagueDao().deleteLeague(league)
    }

    override suspend fun isLeagueFavorite(leagueId: String): Flow<League?> =
        footKickDatabase.leagueDao().getLeagueById(leagueId)

    override suspend fun addPlayerToFavorite(player: Player) {
        footKickDatabase.playerDao().insertPlayer(player)
    }

    override suspend fun removePlayerToFavorite(player: Player) {
        footKickDatabase.playerDao().deletePlayer(player)
    }

    override suspend fun isPlayerFavorite(playerId: String): Flow<Player?> =
        footKickDatabase.playerDao().getPlayerById(playerId)

    override suspend fun addTeamToFavorite(teams: Team) =
        footKickDatabase.teamDao().insertTeam(teams)

    override suspend fun removeTeamToFavorite(teams: Team) {
        footKickDatabase.teamDao().deleteTeam(teams)
    }

    override suspend fun isTeamFavorite(teamId: String): Flow<Team?> {
        return footKickDatabase.teamDao().getTeamById(teamId)
    }

    override suspend fun getAllLeagues(): Flow<List<League>> {
        return footKickDatabase.leagueDao().getAllLeagues()
    }

    override suspend fun getAllPlayers(): Flow<List<Player>> {
        return footKickDatabase.playerDao().getAllPlayers()
    }

    override suspend fun getAllTeams(): Flow<List<Team>> {
        return footKickDatabase.teamDao().getAllTeams()
    }

}