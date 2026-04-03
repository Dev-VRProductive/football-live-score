package com.football.data.repository.match

import com.football.datastore.keys.PreferencesKeys
import com.football.domain.repository.DataStoreRepository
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
import kotlinx.coroutines.flow.firstOrNull
import timber.log.Timber

class MatchRepositoryImp @Inject constructor(
    private val demoNiaNetworkDataSource: NiaNetworkDataSource,
    private val networkApi: RetrofitNiaNetwork,
    private val footKickDatabase: FootKickDatabase,
    private val dataStoreRepository: DataStoreRepository
) : MatchRepository {

    private val fixtureCache = java.util.concurrent.ConcurrentHashMap<com.football.model.FixtureQuery, Pair<com.football.model.Fixtures, Long>>()
    private val CACHE_TTL_MS = 30_000L

    override suspend fun getFixtures(query: com.football.model.FixtureQuery): com.football.model.Fixtures {
        val cached = fixtureCache[query]
        val currentTime = System.currentTimeMillis()
        
        if (cached != null && (currentTime - cached.second) < CACHE_TTL_MS) {
            return cached.first
        }
        
        val result = networkApi.getFixtures(query)
        fixtureCache[query] = Pair(result, currentTime)

        return result
    }

    override suspend fun syncAdUnits() {
        try {
            val adsConfig = demoNiaNetworkDataSource.getAdsConfig()
            Timber.tag("Sync").d("AdUnits from Centralized API -> $adsConfig")

            adsConfig.placements.values.forEach { placement ->
                val dbMediators = placement.mediators.map { m ->
                    com.football.score.database.model.AdMediator(
                        id = m.id,
                        mediator_name = m.mediator_name,
                        unit_id = m.unit_id,
                        role = m.role,
                        priority = m.priority,
                        is_bidding = m.is_bidding
                    )
                }

                footKickDatabase.adUnitDao().insertAdUnit(
                    DbAdUnit(
                        key = placement.key,
                        adUnit = placement.mediators.firstOrNull { it.role.equals("PRIMARY", ignoreCase = true) }?.unit_id 
                            ?: placement.mediators.firstOrNull()?.unit_id ?: "",
                        adType = placement.ad_type,
                        refreshRate = placement.refresh_rate,
                        secondaryValue = placement.secondary_value,
                        mediators = dbMediators
                    )
                )
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to sync AdUnits from Centralized API $e")
        }
    }

    override suspend fun saveFallbackAdUnits(adUnits: List<com.football.model.remoteConfig.AdUnitsItem>) {
        adUnits.forEach {
            footKickDatabase.adUnitDao().insertAdUnit(
                DbAdUnit(
                    adUnit = it.adUnit ?: "",
                    key = it.key ?: "",
                    secondaryValue = it.secondaryValue
                )
            )
        }
    }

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

    override suspend fun getRewardedAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.PREDICTION_REWARDED_AD_UNIT)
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
    adType = adType,
    refreshRate = refreshRate,
    secondaryValue = secondaryValue,
    mediators = mediators?.map { m ->
        com.football.model.AdMediator(
            id = m.id ?: "",
            unitId = m.unit_id,
            role = m.role,
            priority = m.priority,
            isBidding = m.is_bidding
        )
    } ?: emptyList()
)
