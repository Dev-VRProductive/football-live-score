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
import com.football.common.extensions.recordException
import com.football.data.AppWidgetKeys.APP_WIDGET_TYPE
import com.football.data.AppWidgetKeys.MATCH_ID
import com.football.data.AppWidgetKeys.PIN_WIDGET_REQUESTED_ACTION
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

        // This fires only once the OS confirms the widget was actually placed, so it's the
        // right moment to jump the user to the home screen to see it, instead of leaving them
        // stranded on the match detail screen they pinned it from.
        context.startActivity(
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        )

        // goAsync() keeps the process alive until pendingResult.finish(), and the coroutine is
        // always finished in the finally block — closes the process-death race the previous
        // fire-and-forget CoroutineScope(Dispatchers.Main).launch { } left open.
        // Seeding is entirely WidgetRefreshScheduler.onWidgetPinned's job now — it used to also
        // happen here via updateExistingWidgets(), which blindly reassigned this matchId onto
        // *every* already-pinned widget of this size (corrupting any other pinned widget's match)
        // and raced GlanceAppWidgetManager's own async bookkeeping just like onWidgetPinned used
        // to, for no benefit over letting one correct seeding path handle it.
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.Main).launch {
            try {
                withContext(Dispatchers.IO) {
                    WidgetRefreshScheduler.onWidgetPinned(
                        context,
                        matchId,
                        intent.getStringExtra(APP_WIDGET_TYPE) ?: ""
                    )
                }
                Toast.makeText(
                    context,
                    context.getString(R.string.pin_app_widget_message),
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                e.recordException()
            } finally {
                pendingResult.finish()
            }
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