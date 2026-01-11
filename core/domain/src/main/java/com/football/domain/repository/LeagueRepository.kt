package com.football.domain.repository

import com.football.common.result.Result
import com.football.model.AdUnit
import com.football.model.Injuries
import com.football.model.Leagues
import kotlinx.coroutines.flow.Flow

interface LeagueRepository {
    suspend fun getLeagues(query: com.football.model.LeagueQuery): Result<Leagues>
    suspend fun getLeagueById(query: com.football.model.LeagueQuery): Result<Leagues>
    suspend fun getInjuries(query: com.football.model.FixtureQuery): Injuries

    suspend fun getListingUnit(): Flow<AdUnit?>
    suspend fun getDetailAdUnit(): Flow<AdUnit?>
}
