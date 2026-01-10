package com.football.domain.domain

import com.football.domain.repository.VenueRepository
import javax.inject.Inject

import com.football.model.VenueQuery

class VenueUseCase @Inject constructor(private val venueRepository: VenueRepository) {
    suspend fun getVenues(query: VenueQuery) = venueRepository.getVenues(query)

}