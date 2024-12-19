package com.football.data.repository.player

import com.football.model.Transfers
import com.football.network.BuildConfig
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.network.retrofit.endpoint.RetrofitNiaNetworkApi
import com.football.score.database.FootKickDatabase
import com.football.score.database.model.Player
import kotlinx.coroutines.flow.Flow
import java.util.HashMap
import javax.inject.Inject

class PlayerRepositoryImp @Inject constructor( private val demoApi: NiaNetworkDataSource, private val api: RetrofitNiaNetwork, private val footKickDatabase: FootKickDatabase) :
    PlayerRepository {
    override suspend fun getPlayerSeason(player: Int) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getPlayersSeason(player) else api.getPlayersSeason(player)

    override suspend fun getPlayersProfile(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getPlayersProfile(hashMap) else api.getPlayersProfile(hashMap)

    override suspend fun getPlayerStatistics(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getPlayerStatistics(hashMap) else api.getPlayerStatistics(hashMap)

    override suspend fun getPlayerTransfers(hashMap: HashMap<String, Any>): Transfers =
        if (BuildConfig.FLAVOR == "demo") demoApi.getTransfers(hashMap) else api.getTransfers(hashMap)


    override suspend fun getPlayerSquad(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getPlayerSquads(hashMap) else api.getPlayerSquads(hashMap)

    override suspend fun getPlayerTeam(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getPlayerTeams(hashMap) else api.getPlayerTeams(hashMap)

    override suspend fun getPlayerTopScores(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getPlayerTopScores(hashMap) else api.getPlayerTopScores(hashMap)

    override suspend fun getPlayerTopAssists(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getPlayerTopAssists(hashMap) else api.getPlayerTopAssists(hashMap)


    override suspend fun getFixtures(hashMap: HashMap<String, Any>)=
        if (BuildConfig.FLAVOR == "demo") demoApi.getFixtures(hashMap) else api.getFixtures(hashMap)

    override suspend fun getPlayerTopYellowCard(hashMap: HashMap<String, Any>)=
        if (BuildConfig.FLAVOR == "demo") demoApi.getPlayerTopYellowCard(hashMap) else api.getPlayerTopYellowCard(hashMap)


    override suspend fun getPlayerTopRedCard(hashMap: HashMap<String, Any>)=
        if (BuildConfig.FLAVOR == "demo") demoApi.getPlayerTopRedCard(hashMap) else api.getPlayerTopRedCard(hashMap)


}