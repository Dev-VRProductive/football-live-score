package com.football.data.repository.firestore

interface FireStoreRepository {
    suspend fun addFCMToken(fcmToken: String)
    suspend fun addFavorite(leagueId: String,type: String)
    suspend fun removeFavorite(leagueId: String,type: String)
}