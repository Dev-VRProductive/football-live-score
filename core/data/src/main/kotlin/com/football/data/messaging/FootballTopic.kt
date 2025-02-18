package com.football.data.messaging

import android.util.Log
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.ktx.messaging

object FootballTopic {
    const val PLAYER = "player_"
    const val TEAM = "team_"
    const val LEAGUE = "league_"

    fun subscribePlayer(playerId: String){
        Firebase.messaging.subscribeToTopic(PLAYER.plus(playerId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FootballTopic", "Subscribed from topic player with id ${playerId} successfully")
                } else {
                    Log.d("FootballTopic", "Failed to unsubscribe from topic", task.exception)
                }
            }
    }

    fun unSubscribePlayer(playerId: String){
        Firebase.messaging.unsubscribeFromTopic(PLAYER.plus(playerId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FootballTopic", "Unsubscribed from topic player with id ${playerId} successfully")
                } else {
                    Log.d("FootballTopic", "Failed to unsubscribe from topic", task.exception)
                }
            }
    }
    fun subscribeLeague(leagueId: String){
        Firebase.messaging.subscribeToTopic(LEAGUE.plus(leagueId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FootballTopic", "Subscribed from topic league with id ${leagueId} successfully")
                } else {
                    Log.d("FootballTopic", "Failed to unsubscribe from topic", task.exception)
                }
            }
    }

    fun unSubscribeLeague(leagueId: String){
        Firebase.messaging.unsubscribeFromTopic(LEAGUE.plus(leagueId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FootballTopic", "Unsubscribed from topic league with id ${leagueId} successfully")
                } else {
                    Log.d("FootballTopic", "Failed to unsubscribe from topic", task.exception)
                }
            }
    }
    fun subscribeTeam(teamId: String){
        Firebase.messaging.subscribeToTopic(TEAM.plus(teamId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FootballTopic", "Subscribed from topic team with id ${teamId} successfully")
                } else {
                    Log.d("FootballTopic", "Failed to unsubscribe from topic", task.exception)
                }
            }
    }

    fun unSubscribeTeam(teamId: String){
        Firebase.messaging.unsubscribeFromTopic(TEAM.plus(teamId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FootballTopic", "Unsubscribed from topic team with id ${teamId} successfully")
                } else {
                    Log.d("FootballTopic", "Failed to unsubscribe from topic", task.exception)
                }
            }
    }
}