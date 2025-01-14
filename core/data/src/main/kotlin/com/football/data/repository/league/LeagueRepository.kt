package com.football.data.repository.league

import com.football.common.result.Result
import com.football.model.Injuries
import com.football.model.Leagues

interface LeagueRepository {
    suspend fun getLeagues(hashMap: HashMap<String, Any>): Leagues
    suspend fun getLeagueById(hashMap: HashMap<String, Any>): Leagues
    suspend fun getLeagueSeasons(hashMap: HashMap<String, Any>): Result<List<Int>>
    suspend fun getInjuries(hashMap: HashMap<String, Any>): Injuries


}