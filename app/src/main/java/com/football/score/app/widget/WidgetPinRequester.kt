package com.football.score.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.football.common.extensions.recordException
import com.football.common.extensions.toStringOrEmpty
import com.football.data.AppWidgetKeys
import com.football.data.AppWidgetKeys.APP_WIDGET_TYPE
import com.football.data.AppWidgetKeys.MATCH_ID
import com.football.data.AppWidgetKeys.WIDGET_MESSAGE_ACTION
import com.football.score.app.widget.reciever.ScoreSmallWidgetReceiver
import com.football.score.app.widget.reciever.ScoreWidgetReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Handles the "pin a match widget to the home screen" request flow, plus the follow-up broadcast
 * the widget module sends back asking to open that pin dialog. Registers/unregisters its own
 * receiver via [DefaultLifecycleObserver] on the activity's own lifecycle, so callers don't need
 * matching onResume/onPause overrides.
 */
class WidgetPinRequester(
    private val activity: ComponentActivity,
    private val onWidgetSelected: (widgetType: String, matchId: String) -> Unit
) : DefaultLifecycleObserver {

    init {
        activity.lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        val filter = IntentFilter(WIDGET_MESSAGE_ACTION)
        ContextCompat.registerReceiver(
            activity,
            widgetMessageReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop(owner: LifecycleOwner) {
        activity.unregisterReceiver(widgetMessageReceiver)
    }

    fun requestPinWidget(matchId: String, widgetType: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val appWidgetManager = AppWidgetManager.getInstance(activity)
        val widgetProvider = if (widgetType == "small") {
            ComponentName(activity, ScoreSmallWidgetReceiver::class.java)
        } else {
            ComponentName(activity, ScoreWidgetReceiver::class.java)
        }

        if (!appWidgetManager.isRequestPinAppWidgetSupported) return

        // Snapshot which glance ids already exist for this size *before* the OS shows the pin
        // confirmation — the user confirming it takes far longer than this fetch, so by the time
        // requestPinAppWidget's success callback runs (WidgetRefreshScheduler.onWidgetPinned),
        // there's a reliable "before" set to diff the newly-added glance id against.
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            WidgetRefreshScheduler.snapshotBeforePin(activity.applicationContext, widgetType)
        }

        val successIntent = if (widgetType == "small") {
            Intent(activity, ScoreSmallWidgetReceiver::class.java)
        } else {
            Intent(activity, ScoreWidgetReceiver::class.java)
        }.apply {
            action = AppWidgetKeys.PIN_WIDGET_REQUESTED_ACTION
            putExtra(MATCH_ID, matchId)
            putExtra(APP_WIDGET_TYPE, widgetType)
        }

        val successCallback = PendingIntent.getBroadcast(
            activity, 0, successIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )

        try {
            appWidgetManager.requestPinAppWidget(widgetProvider, Bundle(), successCallback)
            onWidgetSelected(widgetType, matchId)
        } catch (e: Exception) {
            e.recordException()
        }
    }

    private val widgetMessageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != WIDGET_MESSAGE_ACTION) return
            if (intent.getStringExtra("source") != "widget") return
            val matchId = intent.getStringExtra(MATCH_ID).toStringOrEmpty()
            val widgetType = intent.getStringExtra(APP_WIDGET_TYPE).toStringOrEmpty()
            Timber.d("WidgetPinRequester: pin request from widget module for match $matchId")
            requestPinWidget(matchId, widgetType)
        }
    }
}
