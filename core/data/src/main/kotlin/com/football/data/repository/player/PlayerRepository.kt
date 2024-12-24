package com.football.data.repository.player

import com.football.common.result.Result
import com.football.model.Fixtures
import com.football.model.PlayerProfile
import com.football.model.PlayerSeasons
import com.football.model.PlayerSquad
import com.football.model.PlayerStatistics
import com.football.model.PlayerTeams
import com.football.model.PlayerTopAssists
import com.football.model.PlayerTopRedCard
import com.football.model.PlayerTopScores
import com.football.model.PlayerTopYellowCard
import com.football.model.Transfers
import com.football.score.database.model.Player
import com.football.score.database.model.Team
import kotlinx.coroutines.flow.Flow
import retrofit2.Call
import java.util.HashMap

interface PlayerRepository {
    suspend fun getPlayerSeason(player:Int): PlayerSeasons
    suspend fun getPlayersProfile(hashMap: HashMap<String,Any>): PlayerProfile
    suspend fun getPlayerStatistics(hashMap: HashMap<String,Any>): PlayerStatistics
    suspend fun getPlayerTransfers(hashMap: HashMap<String,Any>): Transfers
    suspend fun getPlayerSquad(hashMap: HashMap<String,Any>): PlayerSquad
    suspend fun getPlayerTeam(hashMap: HashMap<String,Any>): PlayerTeams
    suspend fun getPlayerTopScores(hashMap: HashMap<String,Any>): PlayerTopScores
    suspend fun getPlayerTopAssists(map: HashMap<String,Any>): PlayerTopAssists
    suspend fun getFixtures(hashMap: HashMap<String, Any>): Fixtures
    suspend fun getPlayerTopYellowCard(map: HashMap<String,Any>): PlayerTopYellowCard
    suspend fun getPlayerTopRedCard(map: HashMap<String,Any>): PlayerTopRedCard

}