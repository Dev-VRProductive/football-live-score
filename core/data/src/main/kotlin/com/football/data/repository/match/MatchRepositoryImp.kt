package com.football.data.repository.match

import com.football.datastore.keys.PreferencesKeys
import com.football.domain.repository.MatchRepository
import com.football.model.AdUnit
import com.football.model.FixtureDetail
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.score.database.FootKickDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import com.football.score.database.model.AdUnit as DbAdUnit

class MatchRepositoryImp @Inject constructor(
    private val demoNiaNetworkDataSource: NiaNetworkDataSource,
    private val networkApi: RetrofitNiaNetwork,
    private val footKickDatabase: FootKickDatabase
) : MatchRepository {

    override suspend fun getFixtures(query: com.football.model.FixtureQuery) =
        networkApi.getFixtures(query)

    override suspend fun getFixtureDetail(query: com.football.model.FixtureQuery): FixtureDetail =
        networkApi.getFixtureDetail(query)

    override suspend fun getWidgetDetail(query: com.football.model.FixtureQuery): FixtureDetail =
        networkApi.getWidgetScore(query)

    override suspend fun getPredictions(id: String) =
        networkApi.getPredictions(id)

    override suspend fun getHeadToHead(query: com.football.model.H2HQuery) =
        networkApi.getFixturesHeadtoHead(query)

    override suspend fun getH2hUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.H2H_LISTING_AD_UNIT)
            .map { it?.toDomain() }
    }

    override suspend fun getListingAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.MATCH_LISTING_AD_UNIT)
            .map { it?.toDomain() }
    }

    override suspend fun getDetailAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.MATCH_DETAIL_AD_UNIT)
            .map { it?.toDomain() }
    }

    override suspend fun getHomeAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.HOME_AD_UNIT)
            .map { it?.toDomain() }
    }

    override suspend fun getOdds(query: com.football.model.OddsQuery) = networkApi.getOdds(query)
    
    override suspend fun getOddsLive(query: com.football.model.OddsQuery) = networkApi.getOddsLive(query)

    override suspend fun getInjuries(query: com.football.model.FixtureQuery) =
        networkApi.getInjuries(query)
}

private fun DbAdUnit.toDomain() = AdUnit(
    adUnit = adUnit,
    key = key,
    secondaryValue = secondaryValue
)
