package com.football.score.app.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.football.data.AppWidgetKeys
import com.football.common.Param
import com.football.domain.repository.MatchRepository
import com.football.datastore.keys.PreferencesKeys
import com.football.score.app.widget.ui.MatchAppSmallWidget
import com.football.score.app.widget.ui.MatchAppWidget
import com.football.model.FixtureQuery
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.time.ZoneId

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppWidgetEntryPoint {
    fun getRepository(): MatchRepository
}

@HiltWorker
class MatchUpdateWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    val tag = MatchUpdateWorker::class.java.name

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            Timber.tag(tag).e("Inside Worker")

            val appWidgetEntryPoint = EntryPointAccessors.fromApplication(
                context.applicationContext, AppWidgetEntryPoint::class.java
            )
            val matchId =
                inputData.getString(AppWidgetKeys.MATCH_ID) ?: return@withContext Result.failure()
            val widgetType = inputData.getString(AppWidgetKeys.APP_WIDGET_TYPE)
                ?: return@withContext Result.failure()

            val query = FixtureQuery(
                id = matchId.toIntOrNull(),
                timezone = ZoneId.systemDefault().toString()
            )
            val apiResponse = appWidgetEntryPoint.getRepository().getWidgetDetail(query).response
            val result = apiResponse?.first()

            // Update widget state and UI
            val manager = GlanceAppWidgetManager(context)
            val glanceIds =
                if (widgetType == "small") manager.getGlanceIds(MatchAppSmallWidget::class.java) else manager.getGlanceIds(
                    MatchAppWidget::class.java
                )
            Timber.tag(tag).e(" Worker Date: ${apiResponse}")

            glanceIds.forEach { glanceId ->
                try {
                    updateAppWidgetState(
                        context,
                        definition = PreferencesGlanceStateDefinition,
                        glanceId = glanceId
                    ) { prefs ->
                        prefs.toMutablePreferences().apply {
                            this[PreferencesKeys.MATCH_ID] = matchId
                            this[PreferencesKeys.WIDGET_TYPE] = widgetType // or dynamic from worker
                            this[PreferencesKeys.MATCH_DATA] =
                                Json { ignoreUnknownKeys = true }.encodeToString(result) // or dynamic from worker
                        }
                    }
                    if (widgetType == "small") {
                        MatchAppSmallWidget().update(context, glanceId)
                    } else {
                        MatchAppWidget().update(context, glanceId)
                    }
                } catch (e: IllegalArgumentException) {
                    Timber.tag(tag)
                        .e("Attempted to update a deleted widget with id: $glanceId ${e.localizedMessage}")

                    // Continue to the next widget ID
                } catch (e: Exception) {
                    Timber.tag(tag)
                        .e("Error updating widget with id: $glanceId ${e.localizedMessage}")
                    // Handle other potential errors during update
                }
            }

            Result.success()
        } catch (e: Exception) {
            Timber.tag(tag).e("Error in MatchWidgetWorker ${e.localizedMessage}")
            Result.failure()
        }
    }
}
