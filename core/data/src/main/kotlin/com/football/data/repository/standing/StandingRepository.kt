package com.football.data.repository.standing

import com.football.common.result.Result
import com.football.model.Standings
import retrofit2.Call

interface StandingRepository {

    suspend fun getStandings(hashMap: HashMap<String, Any>): Standings
}