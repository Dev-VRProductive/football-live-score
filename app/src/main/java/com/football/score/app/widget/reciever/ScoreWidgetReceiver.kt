package com.football.score.app.widget.reciever

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import com.football.common.R
import com.football.common.extensions.recordException
import com.football.data.AppWidgetKeys.APP_WIDGET_TYPE
import com.football.data.AppWidgetKeys.MATCH_ID
import com.football.data.AppWidgetKeys.PIN_WIDGET_REQUESTED_ACTION
import com.football.datastore.keys.PreferencesKeys
import com.football.score.app.widget.WidgetRefreshScheduler
import com.football.score.app.widget.ui.MatchAppWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

@RequiresApi(Build.VERSION_CODES.O)
class ScoreWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MatchAppWidget()


    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        Timber.e("FootballScoreWidgetReceiver : ${intent.action}'; ${intent.data}")
        if (intent.action != PIN_WIDGET_REQUESTED_ACTION) return
        val matchId = intent.getStringExtra(MATCH_ID) ?: return

        // goAsync() keeps the process alive until pendingResult.finish(), and the coroutine is
        // always finished in the finally block — closes the process-death race the previous
        // fire-and-forget CoroutineScope(Dispatchers.Main).launch { } left open.
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.Main).launch {
            try {
                withContext(Dispatchers.IO) {
                    updateExistingWidgets(context, matchId, intent.getStringExtra(APP_WIDGET_TYPE))
                    WidgetRefreshScheduler.onWidgetPinned(context, matchId, intent.getStringExtra(APP_WIDGET_TYPE) ?: "")
                }
                Toast.makeText(context, context.getString(R.string.pin_app_widget_message), Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.recordException()
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun updateExistingWidgets(context: Context, matchId: String, widgetType: String?) {
        val manager = GlanceAppWidgetManager(context)
        val glanceIds = manager.getGlanceIds(MatchAppWidget::class.java)
        glanceIds.forEach { glanceId ->
            updateAppWidgetState(
                context = context,
                definition = MatchAppWidget().stateDefinition,
                glanceId = glanceId
            ) { preferences ->
                preferences.toMutablePreferences().apply {
                    this[PreferencesKeys.MATCH_ID] = matchId
                    this[PreferencesKeys.WIDGET_TYPE] = widgetType ?: "big"

                }
            }
            glanceAppWidget.update(context, glanceId)
        }
        glanceAppWidget.updateAll(context)

    }


    override fun onEnabled(context: Context?) {
        super.onEnabled(context)

    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
    }
}