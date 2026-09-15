package com.football.score.app.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.football.data.AppWidgetKeys
import com.football.data.AppWidgetKeys.APP_WIDGET_TYPE
import com.football.data.AppWidgetKeys.MATCH_ID
import com.football.datastore.keys.PreferencesKeys
import com.football.score.app.widget.ui.MatchAppSmallWidget
import com.football.score.app.widget.ui.MatchAppWidget
import java.util.concurrent.TimeUnit

/**
 * Keeps pinned match widgets fresh without exact alarms.
 *
 * The previous design (see git history / the engineering audit) had each pinned widget
 * self-reschedule an `AlarmManager.setExactAndAllowWhileIdle` wake-up every 60 seconds for as
 * long as it was pinned — the most battery-expensive scheduling primitive Android offers, used
 * here purely to poll. This replaces that with two WorkManager-only paths:
 *  - an immediate targeted [MatchUpdateWorker] run on pin (and whenever a live-match push for
 *    that exact match arrives via [com.football.score.app.FirebaseMessage] — see
 *    [enqueueTargetedRefresh]), for near-real-time updates without ever polling;
 *  - a battery-respecting periodic sweep ([ensurePeriodicSafetyNetScheduled]) that refreshes
 *    every currently pinned widget on a fixed interval, as a floor in case a push is ever missed.
 */
object WidgetRefreshScheduler {

    private const val PERIODIC_SAFETY_NET_INTERVAL_MINUTES = 15L

    /**
     * Call when a widget is pinned: seeds its initial state and fetches data immediately.
     */
    suspend fun onWidgetPinned(context: Context, matchId: String, size: String) {
        val widgetClass = if (size == "small") MatchAppSmallWidget::class.java else MatchAppWidget::class.java

        GlanceAppWidgetManager(context.applicationContext).getGlanceIds(widgetClass)
            .firstOrNull()?.let { glanceId ->
                setMatchIdForWidget(context, glanceId, matchId, size)
            }

        enqueueTargetedRefresh(context, matchId, size)
        ensurePeriodicSafetyNetScheduled(context)
    }

    /**
     * Enqueues an immediate, targeted refresh for one match. Safe to call from a push-receive
     * callback (e.g. on an incoming live-match FCM message) as well as from the pin flow — it
     * only touches widget instances currently showing [matchId], never anyone else's.
     */
    fun enqueueTargetedRefresh(context: Context, matchId: String, widgetType: String? = null) {
        val data = if (widgetType != null) {
            workDataOf(MATCH_ID to matchId, APP_WIDGET_TYPE to widgetType)
        } else {
            workDataOf(MATCH_ID to matchId)
        }
        val request = OneTimeWorkRequestBuilder<MatchUpdateWorker>()
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }

    /**
     * Ensures the periodic safety-net sweep is scheduled. Idempotent (KEEP policy) — safe to
     * call on every pin and at app startup; it's a no-op if already scheduled.
     */
    fun ensurePeriodicSafetyNetScheduled(context: Context) {
        val request = PeriodicWorkRequestBuilder<MatchUpdateWorker>(
            PERIODIC_SAFETY_NET_INTERVAL_MINUTES, TimeUnit.MINUTES
        )
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .addTag(AppWidgetKeys.UNIQUE_WORK_NAME)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            AppWidgetKeys.UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private suspend fun setMatchIdForWidget(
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

        if (size == "small") {
            MatchAppSmallWidget().update(context, glanceId)
        } else {
            MatchAppWidget().update(context, glanceId)
        }
    }
}
