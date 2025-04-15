package com.football.data.repository.player

import com.football.common.result.Result
import com.football.datastore.keys.PreferencesKeys
import com.football.model.AllPlayers
import com.football.model.SuggestedPlayers
import com.football.model.Transfers
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.score.database.FootKickDatabase
import com.football.score.database.model.AdUnit
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PlayerRepositoryImp @Inject constructor(
    private val demoApi: NiaNetworkDataSource,
    private val api: RetrofitNiaNetwork,
    private val footKickDatabase: FootKickDatabase
) : PlayerRepository {

    override suspend fun getPlayerSeason(player: String) = api.getPlayersSeason(
        player
    )

    override suspend fun getPlayersProfile(hashMap: HashMap<String, Any>) = api.getPlayersProfile(
        hashMap
    )

    override suspend fun getPlayerStatistics(hashMap: HashMap<String, Any?>) =
        api.getPlayerStatistics(
            hashMap
        )

    override suspend fun getPlayerTransfers(hashMap: HashMap<String, Any>): Transfers =
        api.getTransfers(
            hashMap
        )

    override suspend fun getFixtures(hashMap: HashMap<String, Any>) = api.getFixtures(hashMap)

    override suspend fun getSuggestedPlayers(): Result<SuggestedPlayers> {
        return api.getSuggestedPlayers()
    }

    override suspend fun getDetailAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.PLAYER_DETAIL_AD_UNIT)

    }

    override suspend fun getPlayerSquad(hashMap: HashMap<String, Any>) = api.getPlayerSquads(
        hashMap
    )

    override suspend fun getAllPlayers(hashMap: HashMap<String, Any>): AllPlayers =
        api.getAllPlayer(
            hashMap
        )


}