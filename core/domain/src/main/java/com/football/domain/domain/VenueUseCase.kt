package com.football.domain.domain

import com.football.data.repository.venue.VenueRepository
import javax.inject.Inject

class VenueUseCase @Inject constructor(private val venueRepository: VenueRepository) {
    suspend fun getVenues(hashMap: HashMap<String, Any>) = venueRepository.getVenues(hashMap)

}