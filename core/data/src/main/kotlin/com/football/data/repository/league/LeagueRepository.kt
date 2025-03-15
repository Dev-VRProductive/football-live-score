package com.football.data.repository.league

import com.football.common.result.Result
import com.football.model.Injuries
import com.football.model.Leagues
import com.football.score.database.model.AdUnit
import kotlinx.coroutines.flow.Flow

interface LeagueRepository {
    suspend fun getLeagues(hashMap: HashMap<String, Any>): Result<Leagues>
    suspend fun getLeagueById(hashMap: HashMap<String, Any>): Result<Leagues>
    suspend fun getInjuries(hashMap: HashMap<String, Any>): Injuries

    suspend fun getListingUnit(): Flow<AdUnit?>
    suspend fun getDetailAdUnit(): Flow<AdUnit?>

}