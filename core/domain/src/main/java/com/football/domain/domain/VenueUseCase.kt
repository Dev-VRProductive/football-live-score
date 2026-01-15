package com.football.domain.domain

import com.football.domain.repository.VenueRepository
import com.football.model.VenueQuery
import javax.inject.Inject

class VenueUseCase @Inject constructor(private val venueRepository: VenueRepository) {
    suspend fun getVenues(query: VenueQuery) = venueRepository.getVenues(query)

}