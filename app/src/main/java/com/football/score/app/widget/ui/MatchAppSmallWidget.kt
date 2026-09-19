package com.football.score.app.widget.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceComposable
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.football.common.extensions.getDeeplink
import com.football.common.result.Result
import com.football.datastore.keys.PreferencesKeys.MATCH_DATA
import com.football.datastore.keys.PreferencesKeys.MATCH_ID
import com.football.datastore.keys.PreferencesKeys.WIDGET_TYPE
import com.football.model.FixtureDetail
import com.football.score.app.MainActivity
import designsystem.component.MatchMiniWidgetContent
import designsystem.component.greenColor
import kotlinx.serialization.json.Json
import timber.log.Timber

class MatchAppSmallWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition


    override suspend fun provideGlance(context: Context, id: GlanceId) {

        provideContent {
            SmallContent(context)
        }
    }


}

@Composable
@GlanceComposable
fun SmallContent(context1: Context) {

    val prefs = currentState<Preferences>()
    val matchId = prefs[MATCH_ID] ?: "Unknown"
    val widgetType = prefs[WIDGET_TYPE] ?: "Unknown"
    val matchData = prefs[MATCH_DATA] ?: ""
    val fetchFailed = prefs[com.football.datastore.keys.PreferencesKeys.WIDGET_FETCH_ERROR] ?: false

    var fixtureDetailResult by remember {
        mutableStateOf<Result<FixtureDetail.Response?>>(Result.Loading())
    }

    if (matchId != "Unknown" && widgetType != "Unknown" && matchData != "") {
        fixtureDetailResult = try {
            val data = Json {
                ignoreUnknownKeys = true
            }.decodeFromString<FixtureDetail.Response>(matchData)
            Result.Success(data)
        } catch (e: Exception) {
            Result.Error(Exception("No Data Found"))

        }
    } else if (matchId != "Unknown" && widgetType != "Unknown" && fetchFailed) {
        // See MatchAppWidget.Content's identical branch: without this, a failed fetch is
        // indistinguishable from the pending-first-fetch state and shows a spinner forever.
        fixtureDetailResult =
            Result.Error(Exception("Couldn't load match data. Will retry automatically."))
    }
    GlanceTheme {
        var data by remember { mutableStateOf<FixtureDetail.Response?>(null) }
        val deeplinkPair = ActionParameters.Key<String>("deeplink")

        val deepLink = data?.getDeeplink()
        val actionParams = actionParametersOf(
            deeplinkPair to (deepLink ?: "format11://")
        )
        val action = actionStartActivity<MainActivity>(parameters = actionParams)
        WithMiniWidgetBackground(action) {

            when (fixtureDetailResult) {
                is Result.Error -> {
                    val exception = (fixtureDetailResult as Result.Error).exception
                    Timber.e("Error getting the fixture ${exception.localizedMessage}")
                    CantShowContent(exception.localizedMessage)
                }

                is Result.Loading<*> -> {
                    Timber.d("Loading data")
                    LoadingContent()
                }

                is Result.Success<*> -> {
                    if ((fixtureDetailResult as Result.Success<*>).data is FixtureDetail.Response?) {
                        data =
                            (fixtureDetailResult as Result.Success<Any?>).data as FixtureDetail.Response?
                        data?.apply {
                            // Refresh scheduling is now WorkManager-only (no more per-match
                            // AlarmManager alarm to cancel here); the periodic safety-net sweep
                            // harmlessly re-fetches a finished match's unchanging final score
                            // until the widget is removed.
                            MatchMiniWidgetContent(
                                this
                            )
                        }
                    }
                }

            }
        }
    }
}

@Composable
fun WithMiniWidgetBackground(action: Action, content: @Composable () -> Unit) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = GlanceModifier.fillMaxSize().background(greenColor).padding(16.dp)
                .clickable(action)
        ) {
        }
        content()
    }
}



