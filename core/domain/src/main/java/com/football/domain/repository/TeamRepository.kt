package com.football.domain.repository

import com.football.common.result.Result
import com.football.model.AdUnit
import com.football.model.Fixtures
import com.football.model.PlayerSquad
import com.football.model.SuggestedTeams
import com.football.model.TeamCoach
import com.football.model.TeamStats
import com.football.model.Teams
import com.football.model.Transfers
import kotlinx.coroutines.flow.Flow

interface TeamRepository {
    suspend fun getTeams(query: com.football.model.TeamQuery): Teams
    suspend fun getMatches(query: com.football.model.FixtureQuery): Fixtures
    suspend fun getTeamStatistics(query: com.football.model.TeamQuery): TeamStats
    suspend fun getTeamCoachs(teamId: Int): Result<List<TeamCoach>>
    suspend fun getTeamTransfers(query: com.football.model.TransferQuery): Transfers
    suspend fun getSquads(query: com.football.model.PlayerQuery): PlayerSquad
    suspend fun getSuggestedTeams(): SuggestedTeams
    suspend fun getDetailAdUnit(): Flow<AdUnit?>
    suspend fun getTrophies(query: com.football.model.TrophyQuery): com.football.model.Trophies
}
