package com.football.data.repository.standing

import com.football.model.Standings

interface StandingRepository {

    suspend fun getStandings(hashMap: HashMap<String, Any>): Standings
}