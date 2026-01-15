package com.football.domain.repository

import com.football.common.result.Result
import com.football.model.AdUnit
import com.football.model.AllPlayers
import com.football.model.Fixtures
import com.football.model.PlayerProfile
import com.football.model.PlayerSeasons
import com.football.model.PlayerSquad
import com.football.model.PlayerStatistics
import com.football.model.SuggestedPlayers
import com.football.model.Transfers
import kotlinx.coroutines.flow.Flow

interface PlayerRepository {
    suspend fun getPlayerSeason(player: String): PlayerSeasons
    suspend fun getPlayersProfile(query: com.football.model.PlayerQuery): PlayerProfile
    suspend fun getPlayerStatistics(query: com.football.model.PlayerQuery): PlayerStatistics
    suspend fun getPlayerTransfers(query: com.football.model.TransferQuery): Transfers
    suspend fun getPlayerSquad(query: com.football.model.PlayerQuery): PlayerSquad
    suspend fun getAllPlayers(query: com.football.model.PlayerQuery): AllPlayers
    suspend fun getFixtures(query: com.football.model.FixtureQuery): Fixtures
    suspend fun getSuggestedPlayers(): Result<SuggestedPlayers>
    suspend fun getDetailAdUnit(): Flow<AdUnit?>
    suspend fun getTrophies(query: com.football.model.TrophyQuery): com.football.model.Trophies
}
