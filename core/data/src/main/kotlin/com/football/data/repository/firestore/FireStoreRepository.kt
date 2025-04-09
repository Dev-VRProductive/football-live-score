package com.football.data.repository.firestore

import com.football.model.League
import com.football.model.Player
import com.football.model.Team


interface FireStoreRepository {
    suspend fun addFCMToken(fcmToken: String)
    suspend fun addFavTeam(team: Team, onSuccess: (Boolean) -> Unit)
    suspend fun addFavPlayer(player: Player, onSuccess: (Boolean) -> Unit)
    suspend fun addFavLeague(league: League, onSuccess: (Boolean) -> Unit)
    suspend fun removeFavorite(leagueId: String, type: String, onSuccess: (Boolean) -> Unit)
}