package com.football.data.repository.standing

import com.football.network.BuildConfig
import com.football.network.demo.DemoNiaNetworkDataSource
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import javax.inject.Inject

class StandingsRepositoryImp @Inject constructor(private val demoApi: DemoNiaNetworkDataSource, private val api : RetrofitNiaNetwork) :
    StandingRepository {
    override suspend fun getStandings(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getStandings(hashMap) else api.getStandings(hashMap)
}