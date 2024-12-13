package com.football.domain.domain

import com.football.common.extensions.execute
import com.football.common.result.Result
import com.football.data.repository.standing.StandingRepository
import com.football.model.Standings
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class StandingUseCase @Inject constructor(private val standingRepository: StandingRepository) {
     fun getStandings(hashMap: HashMap<String, Any>) = flow {
         mapStandings(hashMap)
     }.execute()

    private suspend fun FlowCollector<Result.Success<Standings>>.mapStandings(hashMap: HashMap<String, Any>) {
        val response = standingRepository.getStandings(hashMap)
        emit(Result.Success(response))
    }
}