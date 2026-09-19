package com.football.data.messaging

import com.google.firebase.messaging.FirebaseMessaging
import timber.log.Timber

object FootballTopic {
    const val PLAYER = "player_"
    const val TEAM = "team_"
    const val LEAGUE = "league_"
    const val GENERAL = "general"

    fun subscribePlayer(playerId: String) {
        FirebaseMessaging.getInstance().subscribeToTopic(PLAYER.plus(playerId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Timber.d("FootballTopic Subscribed from topic player with id ${playerId} successfully")
                } else {
                    Timber.e(task.exception)

                }
            }
    }

    fun unSubscribePlayer(playerId: String) {
        FirebaseMessaging.getInstance().unsubscribeFromTopic(PLAYER.plus(playerId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Timber.d("FootballTopic Unsubscribed from topic player with id ${playerId} successfully")
                } else {
                    Timber.e(task.exception)
                }
            }
    }

    fun subscribeLeague(leagueId: String) {
        FirebaseMessaging.getInstance().subscribeToTopic(LEAGUE.plus(leagueId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Timber.d("FootballTopic Subscribed from topic league with id ${leagueId} successfully")
                } else {
                    Timber.e(task.exception)

                }
            }
    }

    fun unSubscribeLeague(leagueId: String) {
        FirebaseMessaging.getInstance().unsubscribeFromTopic(LEAGUE.plus(leagueId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Timber.d("FootballTopic Unsubscribed from topic league with id ${leagueId} successfully")
                } else {
                    Timber.e(task.exception)

                }
            }
    }

    fun subscribeTeam(teamId: String) {
        FirebaseMessaging.getInstance().subscribeToTopic(TEAM.plus(teamId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Timber.d("FootballTopic Subscribed from topic team with id ${teamId} successfully")
                } else {
                    Timber.e(task.exception)

                }
            }
    }

    fun unSubscribeTeam(teamId: String) {
        FirebaseMessaging.getInstance().unsubscribeFromTopic(TEAM.plus(teamId))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Timber.d("FootballTopic Unsubscribed from topic team with id ${teamId} successfully")
                } else {
                    Timber.e(task.exception)

                }
            }
    }

    fun subscribeGeneralTopic() {
        FirebaseMessaging.getInstance().subscribeToTopic(GENERAL).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Timber.d("FootballTopic Subscribed from ${GENERAL} successfully")
            } else {
                Timber.e(task.exception)

            }
        }
    }
}