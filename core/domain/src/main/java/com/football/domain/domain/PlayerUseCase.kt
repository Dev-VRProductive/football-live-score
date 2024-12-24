package com.football.domain.domain

import com.football.common.extensions.execute
import com.football.common.extensions.toPlayer
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toTeams
import com.football.common.result.Result
import com.football.data.repository.player.PlayerRepository
import com.football.model.Fixtures
import com.football.model.PlayerProfile
import com.football.model.PlayerSeasons
import com.football.model.PlayerSquad
import com.football.model.PlayerStatistics
import com.football.model.PlayerTeams
import com.football.model.Teams
import com.football.model.Transfers
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import java.util.HashMap
import javax.inject.Inject

class PlayerUseCase @Inject constructor(private val playerRepository: PlayerRepository) {

     fun getPlayerSeason(player: Int)= flow{
         mapPlayerSeason(player)
     }.execute()


    private suspend fun FlowCollector<Result.Success<PlayerSeasons>>.mapPlayerSeason(player: Int) {
        val response = playerRepository.getPlayerSeason(player)
        emit(Result.Success(response))
    }


    fun getProfile(hashMap: HashMap<String, Any>) = flow {
        mapProfile(hashMap)
    }.execute()

    private suspend fun FlowCollector<Result.Success<PlayerProfile>>.mapProfile(hashMap: HashMap<String, Any>) {
        val response = playerRepository.getPlayersProfile(hashMap)
        emit(Result.Success(response))
    }

    fun getPlayerStatistics(hashMap: HashMap<String, Any>) = flow {
        mapPlayerStatistics(hashMap)
    }.execute()

    private suspend fun FlowCollector<Result.Success<PlayerStatistics>>.mapPlayerStatistics(hashMap: HashMap<String, Any>) {
        val response = playerRepository.getPlayerStatistics(hashMap)
        emit(Result.Success(response))
    }

    fun getPlayerTransfers(hashMap: HashMap<String, Any>) = flow {
        mapPlayerTransfers(hashMap)
    }.execute()

    private suspend fun FlowCollector<Result.Success<Transfers>>.mapPlayerTransfers(hashMap: HashMap<String, Any>) {
        val response = playerRepository.getPlayerTransfers(hashMap)
        emit(Result.Success(response))
    }

    fun getPlayerSquad(hashMap: HashMap<String, Any>) = flow {
        mapPlayerSquad(hashMap)
    }.execute()

    private suspend fun FlowCollector<Result.Success<PlayerSquad>>.mapPlayerSquad(hashMap: HashMap<String, Any>) {
        val response = playerRepository.getPlayerSquad(hashMap)
        emit(Result.Success(response))
    }

    fun getPlayerTeams(hashMap: HashMap<String, Any>) = flow {
        mapPlayerTeams(hashMap)
    }.execute()

    private suspend fun FlowCollector<Result.Success<PlayerTeams>>.mapPlayerTeams(hashMap: HashMap<String, Any>) {
        val response = playerRepository.getPlayerTeam(hashMap)
        emit(Result.Success(response))
    }


    suspend fun getPlayerTopScores(hashMap: HashMap<String, Any>) =
        playerRepository.getPlayerTopScores(hashMap)

    suspend fun getPlayerTopAssists(hashMap: HashMap<String, Any>) =
        playerRepository.getPlayerTopAssists(hashMap)

    suspend fun getPlayerTopYellowCard(hashMap: HashMap<String, Any>) =
        playerRepository.getPlayerTopYellowCard(hashMap)

    suspend fun getPlayerTopRedCard(hashMap: HashMap<String, Any>) =
        playerRepository.getPlayerTopRedCard(hashMap)


}