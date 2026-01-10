package com.football.domain.domain

import com.football.common.extensions.execute
import com.football.common.result.Result
import com.football.domain.repository.StandingRepository
import com.football.model.Standings
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

import com.football.model.StandingQuery

class StandingUseCase @Inject constructor(private val standingRepository: StandingRepository) {
    fun getStandings(query: StandingQuery) = flow {
        mapStandings(query)
    }.execute()

    private suspend fun FlowCollector<Result.Success<Standings>>.mapStandings(query: StandingQuery) {
        val response = standingRepository.getStandings(query)
        emit(Result.Success(response))
    }
}