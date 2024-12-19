package com.football.data.repository.team

import com.football.common.result.Result
import com.football.model.Fixtures
import com.football.model.PlayerSquad
import com.football.network.BuildConfig
import com.football.network.demo.DemoNiaNetworkDataSource
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.score.database.FootKickDatabase
import com.football.score.database.model.Team
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TeamRepositoryImp @Inject constructor(
    private val demoApi: DemoNiaNetworkDataSource,
    private val api: RetrofitNiaNetwork
) :
    TeamRepository {
    override suspend fun getTeams(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getTeams(hashMap) else api.getTeams(hashMap)

    override suspend fun getMatches(hashMap: HashMap<String, Any>): Fixtures =
        if (BuildConfig.FLAVOR == "demo") demoApi.getFixtures(hashMap) else api.getFixtures(hashMap)


    override suspend fun getTeamStatistics(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getTeamStatistics(hashMap) else api.getTeamStatistics(
            hashMap
        )

    override suspend fun getTeamCoachs(teamId: Int) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getCoachs(teamId) else api.getCoachs(teamId)


    override suspend fun getTeamTransfers(map: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getTransfers(map) else api.getTransfers(map)

    override suspend fun getSquads(map: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getPlayerSquads(map) else api.getPlayerSquads(map)



}