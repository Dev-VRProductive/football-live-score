package com.football.data.repository.standing

import com.football.domain.repository.StandingRepository
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import javax.inject.Inject

class StandingsRepositoryImp @Inject constructor(
    private val api: RetrofitNiaNetwork
) :
    StandingRepository {
    override suspend fun getStandings(query: com.football.model.StandingQuery) =
        api.getStandings(
            query
        )
}