package com.football.domain.domain

import android.util.Log
import com.football.common.extensions.execute
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toTeams
import com.football.common.result.Result
import com.football.data.repository.datastore.DataStoreRepository
import com.football.data.repository.team.TeamRepository
import com.football.model.Fixtures
import com.football.model.Leagues
import com.football.model.PlayerSquad
import com.football.model.TeamStats
import com.football.model.Teams
import com.football.model.Transfers
import com.football.score.database.model.Team
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class TeamUseCase @Inject constructor(private val teamRepository: TeamRepository,private var dataStoreRepository: DataStoreRepository) {

    fun getTeams(hashMap: HashMap<String, Any>) = flow {
        mapResponse(hashMap)
    }.execute()

    fun getTeamsById(hashMap: HashMap<String, Any>): Flow<Result<Teams>> = flow {
        emit(Result.Loading())
        try {
            // Attempt to get leagues from DataStore
            val cachedLeagues = dataStoreRepository.getTeamInfo(teamId = hashMap["id"].toStringOrEmpty())
            // Check if cached leagues are available
            cachedLeagues.firstOrNull()?.let {
                emit(Result.Success(it))
                return@flow
            }

            // Fetch leagues from network
            val networkLeagues =
                teamRepository.getTeams(hashMap) // Assuming this returns Flow<Result<Leagues>>
            dataStoreRepository.saveTeamInfo(networkLeagues)
            emit(Result.Success(networkLeagues))

        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    private suspend fun FlowCollector<Result.Success<Teams>>.mapResponse(hashMap: HashMap<String, Any>) {
        val response = teamRepository.getTeams(hashMap)
        emit(Result.Success(response))
    }


    fun getTeamStats(hashMap: HashMap<String, Any>) = flow {
        mapStatsResponse(hashMap)
    }.execute()


    private suspend fun FlowCollector<Result.Success<TeamStats>>.mapStatsResponse(hashMap: HashMap<String, Any>) {
        val response = teamRepository.getTeamStatistics(hashMap)
        emit(Result.Success(response))
    }

    suspend fun getTeamCoach(teamId: Int) = teamRepository.getTeamCoachs(teamId)

    fun getTeamTransfers(hashMap: HashMap<String, Any>) = flow {
        mapTeamTransferResponse(hashMap)
    }.execute()


    private suspend fun FlowCollector<Result.Success<Transfers>>.mapTeamTransferResponse(hashMap: HashMap<String, Any>) {
        val response = teamRepository.getTeamTransfers(hashMap)
        emit(Result.Success(response))
    }

    fun getTeamSquads(hashMap: HashMap<String, Any>) = flow {
        mapTeamSquadResponse(hashMap)
    }.execute()


    private suspend fun FlowCollector<Result.Success<PlayerSquad>>.mapTeamSquadResponse(hashMap: HashMap<String, Any>) {
        val response = teamRepository.getSquads(hashMap)
        emit(Result.Success(response))
    }


}