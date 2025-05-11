package com.football.score.app.widget.reciever

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.football.common.R
import com.football.data.AppWidgetKeys.MATCH_ID
import com.football.score.app.widget.AlarmHelper
import com.football.score.app.widget.ui.MatchAppSmallWidget
import timber.log.Timber

@RequiresApi(Build.VERSION_CODES.O)
class ScoreSmallWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MatchAppSmallWidget()
    companion object {
        const val PIN_WIDGET_REQUESTED_ACTION = "com.football.score.PIN_WIDGET_REQUESTED"
        const val UNIQUE_WORK_NAME = "MATCH_WIDGET_PERIODIC_UPDATE"

    }


    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        Timber.e("FootballScoreSmallWidgetReceiver : ${intent.action}'; ${intent.data}")
        val matchId = intent.getStringExtra(MATCH_ID) ?: return

        if (intent.action==PIN_WIDGET_REQUESTED_ACTION){
            AlarmHelper.scheduleAndUpdateData(context, matchId,"small",false)
            Toast.makeText(context,context.getString(R.string.pin_app_widget_message), Toast.LENGTH_SHORT).show()
        }else if (intent.action == UNIQUE_WORK_NAME){
            AlarmHelper.scheduleAndUpdateData(context, matchId,"small",false)
        }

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