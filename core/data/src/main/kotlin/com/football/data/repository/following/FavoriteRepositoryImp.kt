package com.football.data.repository.following

import com.football.domain.repository.FavoriteRepository
import com.football.model.League
import com.football.model.Player
import com.football.model.Team
import com.football.score.database.FootKickDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.model.FavoritesBootstrapResponse
import javax.inject.Inject
import com.football.score.database.model.League as DbLeague
import com.football.score.database.model.Player as DbPlayer
import com.football.score.database.model.Team as DbTeam

class FavoriteRepositoryImp @Inject constructor(
    private val footKickDatabase: FootKickDatabase,
    private val networkDataSource: NiaNetworkDataSource
) : FavoriteRepository {
    override suspend fun addLeagueToFavorite(league: League, isSynced: Boolean) {
        footKickDatabase.leagueDao().insertLeague(league.toEntity(isSynced))
    }

    override suspend fun removeLeagueToFavorite(league: League) {
        footKickDatabase.leagueDao().deleteLeague(league.toEntity())
    }

    override suspend fun isLeagueFavorite(leagueId: String): Flow<League?> =
        footKickDatabase.leagueDao().getLeagueById(leagueId).map { it?.toDomain() }

    override suspend fun addPlayerToFavorite(player: Player, isSynced: Boolean) {
        footKickDatabase.playerDao().insertPlayer(player.toEntity(isSynced))
    }

    override suspend fun removePlayerToFavorite(player: Player) {
        footKickDatabase.playerDao().deletePlayer(player.toEntity())
    }

    override suspend fun isPlayerFavorite(playerId: String): Flow<Player?> =
        footKickDatabase.playerDao().getPlayerById(playerId).map { it?.toDomain() }

    override suspend fun addTeamToFavorite(teams: Team, isSynced: Boolean) =
        footKickDatabase.teamDao().insertTeam(teams.toEntity(isSynced))

    override suspend fun removeTeamToFavorite(teams: Team) {
        footKickDatabase.teamDao().deleteTeam(teams.toEntity())
    }

    override suspend fun isTeamFavorite(teamId: String): Flow<Team?> {
        return footKickDatabase.teamDao().getTeamById(teamId).map { it?.toDomain() }
    }

    override suspend fun getAllLeagues(): Flow<List<League>> {
        return footKickDatabase.leagueDao().getAllLeagues()
            .map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getAllPlayers(): Flow<List<Player>> {
        return footKickDatabase.playerDao().getAllPlayers()
            .map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getAllTeams(): Flow<List<Team>> {
        return footKickDatabase.teamDao().getAllTeams().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getFavoritesBootstrap(country: String?): FavoritesBootstrapResponse {
        return networkDataSource.getFavoritesBootstrap(country)
    }

}

private fun League.toEntity(isSynced: Boolean = false) = DbLeague(
    id = id ?: 0,
    logo = logo.orEmpty(),
    name = name.orEmpty(),
    type = type.orEmpty(),
    synced = isSynced
)

private fun DbLeague.toDomain() = League(
    id = id,
    logo = logo,
    name = name,
    type = type
)

private fun Player.toEntity(isSynced: Boolean = false) = DbPlayer(
    id = id,
    age = age,
    name = name,
    number = number,
    photo = photo,
    position = position
)

private fun DbPlayer.toDomain() = Player(
    id = id,
    age = age,
    name = name,
    number = number,
    photo = photo,
    position = position
)

private fun Team.toEntity(isSynced: Boolean = false) = DbTeam(
    id = id ?: 0,
    code = code,
    country = country,
    founded = founded,
    logo = logo,
    name = name,
    national = national,
    synced = isSynced
)

private fun DbTeam.toDomain() = Team(
    id = id,
    code = code,
    country = country,
    founded = founded,
    logo = logo,
    name = name,
    national = national
)