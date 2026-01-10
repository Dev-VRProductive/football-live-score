package com.football.data.repository.player

import com.football.common.result.Result
import com.football.datastore.keys.PreferencesKeys
import com.football.domain.repository.PlayerRepository
import com.football.model.AdUnit
import com.football.model.AllPlayers
import com.football.model.SuggestedPlayers
import com.football.model.Transfers
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.score.database.FootKickDatabase
import com.football.score.database.model.AdUnit as DbAdUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PlayerRepositoryImp @Inject constructor(
    private val demoApi: NiaNetworkDataSource,
    private val api: RetrofitNiaNetwork,
    private val footKickDatabase: FootKickDatabase
) : PlayerRepository {

    override suspend fun getPlayerSeason(player: String) = api.getPlayersSeason(player)

    override suspend fun getPlayersProfile(query: com.football.model.PlayerQuery) = api.getPlayersProfile(query)

    override suspend fun getPlayerStatistics(query: com.football.model.PlayerQuery) = api.getPlayerStatistics(query)

    override suspend fun getPlayerTransfers(query: com.football.model.TransferQuery): Transfers = api.getTransfers(query)

    override suspend fun getFixtures(query: com.football.model.FixtureQuery) = api.getFixtures(query)

    override suspend fun getSuggestedPlayers(): Result<SuggestedPlayers> {
        return api.getSuggestedPlayers()
    }

    override suspend fun getDetailAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.PLAYER_DETAIL_AD_UNIT)
            .map { it?.toDomain() }
    }

    override suspend fun getTrophies(query: com.football.model.TrophyQuery) = api.getTrophies(query)

    override suspend fun getPlayerSquad(query: com.football.model.PlayerQuery) = api.getPlayerSquads(query)

    override suspend fun getAllPlayers(query: com.football.model.PlayerQuery): AllPlayers = api.getAllPlayer(query)
}

private fun DbAdUnit.toDomain() = AdUnit(
    adUnit = adUnit,
    key = key,
    secondaryValue = secondaryValue
)