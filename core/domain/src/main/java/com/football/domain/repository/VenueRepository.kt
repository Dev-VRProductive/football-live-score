package com.football.domain.repository

import com.football.common.result.Result
import com.football.model.Venue

interface VenueRepository {
    suspend fun getVenues(query: com.football.model.VenueQuery): Result<List<Venue>>
}
