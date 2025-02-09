package com.football.data.messaging

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging

object FootballTopic {
    const val PLAYER = "player_"
    const val TEAM = "team_"

    fun subscribePlayer(playerId: String){
        FirebaseMessaging.getInstance().subscribeToTopic(PLAYER.plus(playerId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FootballTopic", "Subscribed from topic player with id ${playerId} successfully")
                } else {
                    Log.d("FootballTopic", "Failed to unsubscribe from topic", task.exception)
                }
            }
    }

    fun unSubscribePlayer(playerId: String){
        FirebaseMessaging.getInstance().unsubscribeFromTopic(PLAYER.plus(playerId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FootballTopic", "Unsubscribed from topic player with id ${playerId} successfully")
                } else {
                    Log.d("FootballTopic", "Failed to unsubscribe from topic", task.exception)
                }
            }
    }
    fun subscribeTeam(teamId: String){
        FirebaseMessaging.getInstance().subscribeToTopic(TEAM.plus(teamId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FootballTopic", "Subscribed from topic team with id ${teamId} successfully")
                } else {
                    Log.d("FootballTopic", "Failed to unsubscribe from topic", task.exception)
                }
            }
    }

    fun unSubscribeTeam(teamId: String){
        FirebaseMessaging.getInstance().unsubscribeFromTopic(TEAM.plus(teamId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FootballTopic", "Unsubscribed from topic team with id ${teamId} successfully")
                } else {
                    Log.d("FootballTopic", "Failed to unsubscribe from topic", task.exception)
                }
            }
    }
}