package com.football.data.repository.team

import com.football.common.result.Result
import com.football.model.Fixtures
import com.football.model.PlayerSquad
import com.football.model.SuggestedTeams
import com.football.model.TeamCoach
import com.football.model.TeamStats
import com.football.model.Teams
import com.football.model.Transfers
import com.football.score.database.model.AdUnit
import kotlinx.coroutines.flow.Flow

interface TeamRepository {
    suspend fun getTeams(hashMap: HashMap<String, Any>): Teams
    suspend fun getMatches(hashMap: HashMap<String, Any>): Fixtures
    suspend fun getTeamStatistics(hashMap: HashMap<String, Any>): TeamStats
    suspend fun getTeamCoachs(teamId: Int): Result<List<TeamCoach>>
    suspend fun getTeamTransfers(map: HashMap<String, Any>): Transfers
    suspend fun getSquads(map: HashMap<String, Any>): PlayerSquad
    suspend fun getSuggestedTeams(): SuggestedTeams
    suspend fun getDetailAdUnit(): Flow<AdUnit?>

}