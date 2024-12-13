package com.football.data.repository.venue

import com.football.network.BuildConfig
import com.football.network.demo.DemoNiaNetworkDataSource
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import javax.inject.Inject

class VenueRepositoryImp @Inject constructor(private val demoApi: DemoNiaNetworkDataSource,
                                             private val api: RetrofitNiaNetwork
) :
    VenueRepository {
    override suspend fun getVenues(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoApi.getVenues(hashMap) else api.getVenues(hashMap)

}