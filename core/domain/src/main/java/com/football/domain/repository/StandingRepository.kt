package com.football.domain.repository

import com.football.model.Standings

interface StandingRepository {
    suspend fun getStandings(query: com.football.model.StandingQuery): Standings
}
