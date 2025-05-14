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
import com.football.data.AppWidgetKeys
import com.football.data.AppWidgetKeys.APP_WIDGET_TYPE
import com.football.data.AppWidgetKeys.MATCH_ID
import com.football.datastore.keys.PreferencesKeys
import com.football.score.app.widget.AlarmHelper.scheduleAndUpdateData
import com.football.score.app.widget.ui.MatchAppSmallWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

@RequiresApi(Build.VERSION_CODES.O)
class ScoreSmallWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MatchAppSmallWidget()


    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        Timber.e("  : ${intent.action}'; ${intent.data}")
        val matchId = intent.getStringExtra(MATCH_ID) ?: return

        try {
            if (intent.action == AppWidgetKeys.PIN_WIDGET_REQUESTED_ACTION) {
                //update all widget
                CoroutineScope(Dispatchers.Main).launch {
                    updateExistingWidgets(context, matchId, intent.getStringExtra(APP_WIDGET_TYPE))
                }

                scheduleAndUpdateData(
                    context,
                    matchId,
                    intent.getStringExtra(APP_WIDGET_TYPE) ?: "",
                    false
                )
                Toast.makeText(
                    context,
                    context.getString(R.string.pin_app_widget_message),
                    Toast.LENGTH_SHORT
                ).show()
            } else if (intent.action == AppWidgetKeys.UNIQUE_WORK_NAME) {
                scheduleAndUpdateData(
                    context,
                    matchId,
                    intent.getStringExtra(APP_WIDGET_TYPE) ?: "",
                    false
                )
            }
        } catch (e: Exception) {
            e.recordException()
        }

    }

    private suspend fun updateExistingWidgets(
        context: Context,
        matchId: String,
        widgetType: String?
    ) {
        val manager = GlanceAppWidgetManager(context)
        val glanceIds = manager.getGlanceIds(MatchAppSmallWidget::class.java)
        glanceIds.forEach { glanceId ->
            updateAppWidgetState(
                context = context,
                definition = MatchAppSmallWidget().stateDefinition,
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