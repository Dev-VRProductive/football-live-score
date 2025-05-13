package com.football.score.app.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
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

    /**
     * Schedule a one-time exact alarm for the widget.
     * Will only trigger if match is not completed.
     */
    fun scheduleExactAlarm(context: Context, matchId: String, size: String, isMatchCompleted: Boolean) {
        if (isMatchCompleted) {
            Timber.d("Match $matchId is completed. Skipping alarm scheduling.")
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = if (size == "small") {
            Intent(context, ScoreSmallWidgetReceiver::class.java)
        } else {
            Intent(context, ScoreWidgetReceiver::class.java)
        }.apply {
            action = AppWidgetKeys.UNIQUE_WORK_NAME
            putExtra(MATCH_ID, matchId)
            putExtra(APP_WIDGET_TYPE, size)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            matchId.hashCode(), // Ensures unique request for each match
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

    /**
     * Main function to set widget state, trigger a UI update, and schedule next alarm.
     */
    fun scheduleAndUpdateData(context: Context, matchId: String, size: String, isMatchCompleted: Boolean) {
        val scope = CoroutineScope(Dispatchers.IO)

        val widgetClass =
            if (size == "small") MatchAppSmallWidget::class.java else MatchAppWidget::class.java

        // Step 1: Update state (match ID and size)
        scope.launch {
            GlanceAppWidgetManager(context.applicationContext).getGlanceIds(widgetClass)
                .firstOrNull()?.let { glanceId ->
                setMatchIdForWidget(context, glanceId, matchId, size)
            }
        }

        // Step 2: Trigger API call via worker (to fetch live data)
        if (!isMatchCompleted) {
            Timber.d("Match $matchId is completed. Skipping Api Call.")
            enqueueMatchWorker(context, matchId, size)
        }

        // Step 3: Reschedule the next update
        scheduleExactAlarm(context, matchId, size, isMatchCompleted)
    }

    /**
     * Update the Glance widget state using match ID and widget size.
     */
    suspend fun setMatchIdForWidget(
        context: Context,
        glanceId: GlanceId,
        matchId: String,
        size: String
    ) {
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

        // Trigger UI refresh
        if (size == "small") {
            MatchAppSmallWidget().update(context, glanceId)
        } else {
            MatchAppWidget().update(context, glanceId)
        }
    }

    /**
     * Cancel alarm for a given match (e.g. when user removes widget).
     */
    fun cancelAlarm(context: Context, matchId: String, size: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = if (size == "small") {
            Intent(context, ScoreSmallWidgetReceiver::class.java)
        } else {
            Intent(context, ScoreWidgetReceiver::class.java)
        }.apply {
            action = AppWidgetKeys.UNIQUE_WORK_NAME
            putExtra(MATCH_ID, matchId)
            putExtra(APP_WIDGET_TYPE, size)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            matchId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        Timber.d("Cancelled alarm for match $matchId")
    }

    /**
     * Enqueue a Worker to fetch data from API and save it to Glance state.
     */
    private fun enqueueMatchWorker(context: Context, matchId: String, widgetType: String) {
        val request = OneTimeWorkRequestBuilder<MatchUpdateWorker>()
            .setInputData(workDataOf(MATCH_ID to matchId, APP_WIDGET_TYPE to widgetType))
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }
}
