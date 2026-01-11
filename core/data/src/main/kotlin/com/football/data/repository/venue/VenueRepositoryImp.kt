package com.football.data.repository.venue

import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.domain.repository.VenueRepository
import javax.inject.Inject

class VenueRepositoryImp @Inject constructor(
    private val api: RetrofitNiaNetwork
) :
    VenueRepository {
    override suspend fun getVenues(query: com.football.model.VenueQuery) =
        api.getVenues(query)

}