package com.football.data.repository.league

import com.football.common.extensions.toLeague
import com.football.model.Injuries
import com.football.model.Leagues
import com.football.network.BuildConfig
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.network.retrofit.endpoint.RetrofitNiaNetworkApi
import com.football.score.database.FootKickDatabase
import com.football.score.database.model.League
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LeagueRepositoryImp @Inject constructor(
    private val retrofitNiaNetworkApi: NiaNetworkDataSource,
    private val api: RetrofitNiaNetwork,
    private val footKickDatabase: FootKickDatabase
) : LeagueRepository {
    override suspend fun getLeagues(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") retrofitNiaNetworkApi.getLeagues(hashMap) else api.getLeagues(
            hashMap
        )

    override suspend fun getLeagueById(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") retrofitNiaNetworkApi.getLeagueById(hashMap) else api.getLeagues(
            hashMap
        )


    override suspend fun getLeagueSeasons(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") retrofitNiaNetworkApi.getLeagueSeasons(hashMap) else api.getLeagueSeasons(
            hashMap
        )


    override suspend fun getInjuries(hashMap: HashMap<String, Any>): Injuries =
        if (BuildConfig.FLAVOR == "demo") retrofitNiaNetworkApi.getInjuries(hashMap) else api.getInjuries(
            hashMap
        )


}