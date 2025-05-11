package com.football.score.app.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.football.common.extensions.recordException
import com.football.data.AppWidgetKeys
import com.football.data.AppWidgetKeys.APP_WIDGET_TYPE
import com.football.data.AppWidgetKeys.MATCH_ID
import com.football.datastore.keys.PreferencesKeys
import com.football.score.app.widget.reciever.ScoreSmallWidgetReceiver
import com.football.score.app.widget.reciever.ScoreWidgetReceiver
import com.football.score.app.widget.ui.MatchAppSmallWidget
import com.football.score.app.widget.ui.MatchAppWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

object AlarmHelper {
    fun scheduleExactAlarm(context: Context, matchId: String, size: String, isMatchCompleted: Boolean) {
        // If the match is completed, do not schedule the alarm
        if (isMatchCompleted) {
            Timber.d("Match $matchId is completed. Stopping alarm scheduling.")
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = if (size=="small"){
            Intent(context, ScoreSmallWidgetReceiver::class.java).apply {
                action = AppWidgetKeys.UNIQUE_WORK_NAME
                putExtra(MATCH_ID, matchId)
                putExtra(APP_WIDGET_TYPE, size)
            }
        }else{
            Intent(context, ScoreWidgetReceiver::class.java).apply {
                action = AppWidgetKeys.UNIQUE_WORK_NAME
                putExtra(MATCH_ID, matchId)
                putExtra(APP_WIDGET_TYPE, size)
            }
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            matchId.hashCode(), // Use matchId hash for unique request code
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = System.currentTimeMillis() + 60_000 // 1 minute later

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        } catch (e: SecurityException) {
            e.recordException()
        }
    }

    fun scheduleAndUpdateData(context: Context, matchId: String, size: String, isMatchCompleted: Boolean) {
        // Get the latest pinned widget GlanceId(s)
        // This part remains the same as we still want to update the widget one last time with the final score

        if (size=="small"){
            CoroutineScope(Dispatchers.IO).launch {
                GlanceAppWidgetManager(context).getGlanceIds(MatchAppSmallWidget::class.java).firstOrNull()
                    ?.let { glanceId ->
                        setMatchIdForWidget(context, glanceId, matchId,size)
                    }
            }
        }else{
            CoroutineScope(Dispatchers.IO).launch {
                GlanceAppWidgetManager(context).getGlanceIds(MatchAppWidget::class.java).firstOrNull()
                    ?.let { glanceId ->
                        setMatchIdForWidget(context, glanceId, matchId,size)
                    }
            }
        }
        // Pass the isMatchCompleted flag to scheduleExactAlarm
        scheduleExactAlarm(context, matchId, size, isMatchCompleted)
    }

    suspend fun setMatchIdForWidget(
        context: Context,
        glanceId: GlanceId,
        matchId: String,
        size: String
    ) {
        // Store matchId and size in Preferences state tied to the specific widget
        updateAppWidgetState(
            context = context,
            definition = PreferencesGlanceStateDefinition,
            glanceId = glanceId
        ) { prefs ->
            prefs.toMutablePreferences().apply {
                this[PreferencesKeys.MATCH_ID] = matchId
                this[PreferencesKeys.WIDGET_TYPE] = size
            }
        }
        if (size=="small"){
            MatchAppSmallWidget().update(context, glanceId)
        }else{
            MatchAppWidget().update(context, glanceId)
        }
        // Trigger an update to refresh the widget UI with the new matchId
    }

    // Function to cancel a specific alarm for a match
    fun cancelAlarm(context: Context, matchId: String, size: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = if (size=="small"){
            Intent(context, ScoreSmallWidgetReceiver::class.java).apply {
                action = AppWidgetKeys.UNIQUE_WORK_NAME
                putExtra(MATCH_ID, matchId)
                putExtra(APP_WIDGET_TYPE, size)
            }
        }else{
            Intent(context, ScoreWidgetReceiver::class.java).apply {
                action = AppWidgetKeys.UNIQUE_WORK_NAME
                putExtra(MATCH_ID, matchId)
                putExtra(APP_WIDGET_TYPE, size)
            }
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            matchId.hashCode(), // Use the same request code as when scheduling
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        Timber.d("Cancelled alarm for match $matchId")
    }
}