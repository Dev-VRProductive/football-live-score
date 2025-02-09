package com.football.data.repository.player

import com.football.model.Fixtures
import com.football.model.PlayerProfile
import com.football.model.PlayerSeasons
import com.football.model.PlayerSquad
import com.football.model.PlayerStatistics
import com.football.model.Transfers

interface PlayerRepository {
    suspend fun getPlayerSeason(player: String): PlayerSeasons
    suspend fun getPlayersProfile(hashMap: HashMap<String,Any>): PlayerProfile
    suspend fun getPlayerStatistics(hashMap: HashMap<String,Any?>): PlayerStatistics
    suspend fun getPlayerTransfers(hashMap: HashMap<String,Any>): Transfers
    suspend fun getPlayerSquad(hashMap: HashMap<String,Any>): PlayerSquad
    suspend fun getFixtures(hashMap: HashMap<String, Any>): Fixtures

}