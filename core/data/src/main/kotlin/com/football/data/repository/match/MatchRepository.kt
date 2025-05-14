package com.football.data.repository.match

import com.football.model.FixtureDetail
import com.football.model.FixtureH2H
import com.football.model.FixturePredictions
import com.football.model.Fixtures
import com.football.score.database.model.AdUnit
import kotlinx.coroutines.flow.Flow


interface MatchRepository {
    suspend fun getFixtures(hashMap: HashMap<String, Any>): Fixtures
    suspend fun getFixtureDetail(hashMap: HashMap<String, Any>): FixtureDetail
    suspend fun getWidgetDetail(hashMap: HashMap<String, Any>): FixtureDetail
    suspend fun getPredictions(id: String): FixturePredictions
    suspend fun getHeadToHead(hashMap: HashMap<String, Any>): FixtureH2H
    suspend fun getH2hUnit(): Flow<AdUnit?>
    suspend fun getListingAdUnit(): Flow<AdUnit?>
    suspend fun getDetailAdUnit(): Flow<AdUnit?>
    suspend fun getHomeAdUnit(): Flow<AdUnit?>
}