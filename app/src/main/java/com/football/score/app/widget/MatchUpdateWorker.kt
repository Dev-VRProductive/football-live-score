package com.football.score.app.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.football.data.AppWidgetKeys
import com.football.datastore.keys.PreferencesKeys
import com.football.domain.repository.MatchRepository
import com.football.model.FixtureQuery
import com.football.score.app.widget.ui.MatchAppSmallWidget
import com.football.score.app.widget.ui.MatchAppWidget
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.time.ZoneId

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppWidgetEntryPoint {
    fun getRepository(): MatchRepository
}

private const val SMALL = "small"
private const val BIG = "big"

/**
 * Refreshes pinned match widgets' data.
 *
 * Two modes, selected by whether [AppWidgetKeys.MATCH_ID] is present in the input data:
 * - Targeted (matchId given, from a pin request or an incoming live-match push): refreshes only
 *   the pinned widget instance(s) currently showing that exact match.
 * - Sweep (no matchId — the periodic safety-net tick): refreshes every currently pinned widget
 *   using *its own* stored match id, one API call per distinct widget instance.
 *
 * The previous version of this worker always fetched one match and pushed that data into every
 * pinned widget of a given size, regardless of which match each widget instance was actually
 * showing — with two widgets pinned to two different matches, updating one would silently
 * overwrite the other's data. Keying every refresh off each glance id's own stored match id here
 * fixes that.
 */
@HiltWorker
class MatchUpdateWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    private val tag = MatchUpdateWorker::class.java.name

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val entryPoint = EntryPointAccessors.fromApplication(
                context.applicationContext, AppWidgetEntryPoint::class.java
            )
            val requestedMatchId = inputData.getString(AppWidgetKeys.MATCH_ID)
            val requestedWidgetType = inputData.getString(AppWidgetKeys.APP_WIDGET_TYPE)

            refreshPinnedWidgets(
                MatchAppWidget(),
                BIG,
                requestedMatchId,
                requestedWidgetType,
                entryPoint
            )
            refreshPinnedWidgets(
                MatchAppSmallWidget(),
                SMALL,
                requestedMatchId,
                requestedWidgetType,
                entryPoint
            )

            Result.success()
        } catch (e: Exception) {
            Timber.tag(tag).e(e, "Error in MatchUpdateWorker")
            Result.failure()
        }
    }

    private suspend fun refreshPinnedWidgets(
        widget: GlanceAppWidget,
        sizeLabel: String,
        requestedMatchId: String?,
        requestedWidgetType: String?,
        entryPoint: AppWidgetEntryPoint
    ) {
        // A targeted request for the other size doesn't concern this size's widgets at all.
        if (requestedWidgetType != null && requestedWidgetType != sizeLabel) return

        val glanceIds: List<GlanceId> =
            GlanceAppWidgetManager(context).getGlanceIds(widget::class.java)
        for (glanceId in glanceIds) {
            val currentMatchId = getAppWidgetState(
                context,
                PreferencesGlanceStateDefinition,
                glanceId
            )[PreferencesKeys.MATCH_ID]
            if (currentMatchId.isNullOrBlank() || currentMatchId == "Unknown") continue
            // In targeted mode, only touch the widget(s) actually showing the requested match.
            if (requestedMatchId != null && currentMatchId != requestedMatchId) continue

            refreshOne(widget, sizeLabel, glanceId, currentMatchId, entryPoint)
        }
    }

    private suspend fun refreshOne(
        widget: GlanceAppWidget,
        sizeLabel: String,
        glanceId: GlanceId,
        matchId: String,
        entryPoint: AppWidgetEntryPoint
    ) {
        try {
            val query = FixtureQuery(
                id = matchId.toIntOrNull(),
                timezone = ZoneId.systemDefault().toString()
            )
            val result = entryPoint.getRepository().getWidgetDetail(query).response?.firstOrNull()

            updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
                prefs.toMutablePreferences().apply {
                    this[PreferencesKeys.MATCH_ID] = matchId
                    this[PreferencesKeys.WIDGET_TYPE] = sizeLabel
                    this[PreferencesKeys.MATCH_DATA] =
                        Json { ignoreUnknownKeys = true }.encodeToString(result)
                    this[PreferencesKeys.WIDGET_FETCH_ERROR] = false
                }
            }
            widget.update(context, glanceId)
        } catch (e: IllegalArgumentException) {
            Timber.tag(tag)
                .w("Attempted to update a deleted widget $glanceId: ${e.localizedMessage}")
        } catch (e: Exception) {
            Timber.tag(tag).e(e, "Error updating widget $glanceId for match $matchId")
            // Without this, a failed fetch left MATCH_DATA empty with no signal that a fetch was
            // ever attempted — Content()/SmallContent() then have no way to tell "still loading"
            // apart from "tried and failed", and default to showing the loading spinner forever.
            try {
                updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
                    prefs.toMutablePreferences().apply {
                        this[PreferencesKeys.WIDGET_FETCH_ERROR] = true
                    }
                }
                widget.update(context, glanceId)
            } catch (e: IllegalArgumentException) {
                Timber.tag(tag)
                    .w("Attempted to update a deleted widget $glanceId: ${e.localizedMessage}")
            }
        }
    }
}
