package com.football.data.repository.match

import com.football.datastore.keys.PreferencesKeys
import com.football.domain.repository.DataStoreRepository
import com.football.domain.repository.MatchRepository
import com.football.model.AdUnit
import com.football.model.FixtureDetail
import com.football.model.FixtureQuery
import com.football.model.Fixtures
import com.football.model.LiveMatchUpdate
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.network.websocket.LiveMatchWebSocketDataSource
import com.football.score.database.FootKickDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import timber.log.Timber
import javax.inject.Inject
import com.football.score.database.model.AdUnit as DbAdUnit
// import com.football.score.database.model.FixtureCache as DbFixtureCache

// private const val CACHE_TTL_MS = 30_000L
// private const val FIXTURE_CACHE_MAX_AGE_MS = 7L * 24 * 60 * 60 * 1000 // 7 days

class MatchRepositoryImp @Inject constructor(
    private val demoNiaNetworkDataSource: NiaNetworkDataSource,
    private val networkApi: RetrofitNiaNetwork,
    private val footKickDatabase: FootKickDatabase,
    private val dataStoreRepository: DataStoreRepository,
    private val liveMatchWebSocketDataSource: LiveMatchWebSocketDataSource
) : MatchRepository {

    // private val fixtureJson = Json { ignoreUnknownKeys = true }

    /**
     * Room DB caching for fixtures temporarily commented out.
     * Fixtures are fetched fresh from networkApi directly.
     */
    override suspend fun getFixtures(query: FixtureQuery, forceRefresh: Boolean): Fixtures {
        /*
        val cacheKey = query.toString()
        val now = System.currentTimeMillis()
        val cached = footKickDatabase.fixtureCacheDao().get(cacheKey)

        if (!forceRefresh && cached != null && (now - cached.cachedAt) < CACHE_TTL_MS) {
            val parsedCache = runCatching { fixtureJson.decodeFromString<Fixtures>(cached.json) }.getOrNull()
            if (parsedCache != null && !hasOverdueUnstartedMatches(parsedCache)) {
                return parsedCache
            } else if (parsedCache != null) {
                Timber.w("getFixtures: Room cache contains overdue unstarted matches, bypassing cache for $cacheKey")
            }
        }

        return try {
            val fresh = networkApi.getFixtures(query)
            footKickDatabase.fixtureCacheDao().upsert(
                DbFixtureCache(
                    cacheKey = cacheKey,
                    json = fixtureJson.encodeToString(fresh),
                    cachedAt = now
                )
            )
            footKickDatabase.fixtureCacheDao().evictOlderThan(now - FIXTURE_CACHE_MAX_AGE_MS)
            fresh
        } catch (e: Exception) {
            if (cached == null) throw e
            val parsedCache = runCatching { fixtureJson.decodeFromString<Fixtures>(cached.json) }.getOrNull()
            if (parsedCache == null) throw e
            // Network failed (offline, timeout, ...) — serve the last known data, however
            // stale, rather than an error screen the UI can't recover from on its own.
            Timber.w(e, "getFixtures: network failed, serving stale persisted cache for $cacheKey")
            parsedCache
        }
        */
        return networkApi.getFixtures(query)
    }

    /*
    private fun hasOverdueUnstartedMatches(fixtures: Fixtures, toleranceSeconds: Long = 600L): Boolean {
        val nowSec = System.currentTimeMillis() / 1000L
        return fixtures.response.any { item ->
            val status = item.fixture?.status?.short.orEmpty().uppercase()
            val ts = item.fixture?.timestamp
            (status == "NS" || status == "TBD") && ts != null && ts > 0 && ts < (nowSec - toleranceSeconds)
        }
    }
    */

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
                        adUnit = placement.mediators.firstOrNull {
                            it.role.equals(
                                "PRIMARY",
                                ignoreCase = true
                            )
                        }?.unit_id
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
        return footKickDatabase.adUnitDao()
            .getAdUnitById(PreferencesKeys.PREDICTION_REWARDED_AD_UNIT)
            .map { it?.toDomain() }
    }

    override suspend fun getHomeAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.HOME_AD_UNIT)
            .map { it?.toDomain() }
    }

    override suspend fun getInterstitialAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.INTERSTITIAL_AD_UNIT)
            .map { it?.toDomain() }
    }

    override suspend fun getOdds(query: com.football.model.OddsQuery) = networkApi.getOdds(query)

    override suspend fun getOddsLive(query: com.football.model.OddsQuery) =
        networkApi.getOddsLive(query)

    override suspend fun getInjuries(query: com.football.model.FixtureQuery) =
        networkApi.getInjuries(query)

    override fun observeLiveMatch(fixtureId: Long): Flow<LiveMatchUpdate> =
        liveMatchWebSocketDataSource.observeLiveMatch(fixtureId)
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
