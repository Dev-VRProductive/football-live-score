package com.football.data.repository.match

import com.football.datastore.keys.PreferencesKeys
import com.football.model.FixtureDetail
import com.football.network.BuildConfig
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.score.database.FootKickDatabase
import com.football.score.database.model.AdUnit
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MatchRepositoryImp @Inject constructor(
    private val demoNiaNetworkDataSource: NiaNetworkDataSource,
    private val networkApi: RetrofitNiaNetwork,
    private val footKickDatabase: FootKickDatabase
) :
    MatchRepository {

    override suspend fun getFixtures(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoNiaNetworkDataSource.getFixtures(hashMap) else networkApi.getFixtures(
            hashMap
        )

    override suspend fun getFixtureDetail(hashMap: HashMap<String, Any>): FixtureDetail =
        if (BuildConfig.FLAVOR == "demo") demoNiaNetworkDataSource.getFixtureDetail(hashMap) else networkApi.getFixtureDetail(
            hashMap
        )

    override suspend fun getPredictions(id: String) =
        if (BuildConfig.FLAVOR == "demo") demoNiaNetworkDataSource.getPredictions(id) else networkApi.getPredictions(
            id
        )

    override suspend fun getHeadToHead(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") demoNiaNetworkDataSource.getFixturesHeadtoHead(hashMap) else networkApi.getFixturesHeadtoHead(
            hashMap
        )

    override suspend fun getH2hUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.H2H_LISTING_AD_UNIT)
    }

    override suspend fun getListingAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.MATCH_LISTING_AD_UNIT)
    }

    override suspend fun getDetailAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.MATCH_DETAIL_AD_UNIT)
    }
}
