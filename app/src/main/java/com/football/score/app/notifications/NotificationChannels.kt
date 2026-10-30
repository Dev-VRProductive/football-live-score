package com.football.score.app.notifications

import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.annotation.StringRes
import com.football.score.app.R

/**
 * The alert categories fans can switch on and off in Android settings. The server names one of
 * these ids in every push (`android.notification.channel_id`), so an alert lands in the right
 * category even when the app is closed and Android shows it without our code running.
 *
 * Android fixes a channel's importance once it exists: to change one, give it a new id.
 */
object NotificationChannels {
    const val GROUP_MATCH_ALERTS = "match_alerts"

    const val GOALS = "alerts_goals"
    const val CARDS = "alerts_cards"
    const val MATCH_STATUS = "alerts_match_status"
    const val LINEUPS = "alerts_lineups"
    const val MATCH_EVENTS = "alerts_match_events"
    const val PLAYERS = "alerts_players"
    const val NEWS = "news_general"

    // Created on the fly by versions before 3.0.4, named after the push `type` (always "match")
    private val RETIRED = listOf("match")

    private class Spec(
        val id: String,
        @StringRes val name: Int,
        @StringRes val description: Int,
        val importance: Int,
        val inMatchGroup: Boolean = true,
    )

    private val SPECS = listOf(
        Spec(GOALS, R.string.notification_channel_goals, R.string.notification_channel_goals_desc, NotificationManager.IMPORTANCE_HIGH),
        Spec(CARDS, R.string.notification_channel_cards, R.string.notification_channel_cards_desc, NotificationManager.IMPORTANCE_HIGH),
        Spec(MATCH_STATUS, R.string.notification_channel_match_status, R.string.notification_channel_match_status_desc, NotificationManager.IMPORTANCE_DEFAULT),
        Spec(LINEUPS, R.string.notification_channel_lineups, R.string.notification_channel_lineups_desc, NotificationManager.IMPORTANCE_DEFAULT),
        Spec(MATCH_EVENTS, R.string.notification_channel_match_events, R.string.notification_channel_match_events_desc, NotificationManager.IMPORTANCE_LOW),
        Spec(PLAYERS, R.string.notification_channel_players, R.string.notification_channel_players_desc, NotificationManager.IMPORTANCE_HIGH),
        Spec(NEWS, R.string.notification_channel_news, R.string.notification_channel_news_desc, NotificationManager.IMPORTANCE_DEFAULT, inMatchGroup = false),
    )

    /** Creates every channel; safe to call repeatedly (Android keeps the fan's own settings). */
    fun ensureCreated(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        manager.createNotificationChannelGroup(
            NotificationChannelGroup(GROUP_MATCH_ALERTS, context.getString(R.string.notification_group_match_alerts))
        )
        manager.createNotificationChannels(
            SPECS.map { spec ->
                NotificationChannel(spec.id, context.getString(spec.name), spec.importance).apply {
                    description = context.getString(spec.description)
                    if (spec.inMatchGroup) group = GROUP_MATCH_ALERTS
                }
            }
        )
        RETIRED.forEach(manager::deleteNotificationChannel)
    }

    /**
     * The channel for a push. Current servers send `alertKind`; older pushes only carry
     * `subscribe` (the API event type) and `type`.
     */
    fun channelFor(alertKind: String?, subscribe: String?, type: String?): String =
        when (alertKind?.lowercase()) {
            "goal", "goal_disallowed", "var", "penmiss" -> GOALS
            "red_card", "red" -> CARDS
            "kickoff", "ht", "fulltime", "ft", "reminder", "postponed" -> MATCH_STATUS
            "lineup", "p_lineup" -> LINEUPS
            "yellow", "sub" -> MATCH_EVENTS
            "p_goal", "p_assist", "p_red", "p_sub" -> PLAYERS
            else -> legacyChannelFor(subscribe, type)
        }

    private fun legacyChannelFor(subscribe: String?, type: String?): String =
        when (subscribe?.lowercase()) {
            "goal", "var", "penalty", "own_goal", "normal_goal" -> GOALS
            "red_card" -> CARDS
            "card", "yellow_card", "subst", "substitution" -> MATCH_EVENTS
            "match_start", "fulltime", "schedule" -> MATCH_STATUS
            else -> if (type?.lowercase() == "match") MATCH_STATUS else NEWS
        }
}
