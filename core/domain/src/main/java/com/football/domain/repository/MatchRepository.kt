package com.football.domain.repository

import com.football.model.AdUnit
import com.football.model.FixtureDetail
import com.football.model.FixtureH2H
import com.football.model.FixturePredictions
import com.football.model.Fixtures
import com.football.model.Odds
import kotlinx.coroutines.flow.Flow

interface MatchRepository {
    suspend fun getFixtures(query: com.football.model.FixtureQuery, forceRefresh: Boolean = false): Fixtures
    suspend fun getFixtureDetail(query: com.football.model.FixtureQuery): FixtureDetail
    suspend fun getWidgetDetail(query: com.football.model.FixtureQuery): FixtureDetail
    suspend fun getPredictions(id: String): FixturePredictions
    suspend fun getHeadToHead(query: com.football.model.H2HQuery): FixtureH2H
    suspend fun getH2hUnit(): Flow<AdUnit?>
    suspend fun getListingAdUnit(): Flow<AdUnit?>
    suspend fun getDetailAdUnit(): Flow<AdUnit?>
    suspend fun getRewardedAdUnit(): Flow<AdUnit?>
    suspend fun getHomeAdUnit(): Flow<AdUnit?>
    suspend fun getInterstitialAdUnit(): Flow<AdUnit?>
    suspend fun getOdds(query: com.football.model.OddsQuery): Odds
    suspend fun getOddsLive(query: com.football.model.OddsQuery): Odds
    suspend fun getInjuries(query: com.football.model.FixtureQuery): com.football.model.Injuries
    fun observeLiveMatch(fixtureId: Long): Flow<com.football.model.LiveMatchUpdate>
    suspend fun syncAdUnits()
    suspend fun saveFallbackAdUnits(adUnits: List<com.football.model.remoteConfig.AdUnitsItem>)
}
