package com.football.score.app.widget.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.Button
import androidx.glance.GlanceComposable
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalGlanceId
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.CircularProgressIndicator
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.football.common.R
import com.football.common.extensions.getDeeplink
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.datastore.keys.PreferencesKeys.MATCH_DATA
import com.football.datastore.keys.PreferencesKeys.MATCH_ID
import com.football.datastore.keys.PreferencesKeys.WIDGET_TYPE
import com.football.model.FixtureDetail
import com.football.score.app.MainActivity
import designsystem.component.MatchWidgetContent
import designsystem.component.textColor
import kotlinx.serialization.json.Json
import timber.log.Timber

class MatchAppWidget : GlanceAppWidget() {


    override val stateDefinition = PreferencesGlanceStateDefinition


    override suspend fun provideGlance(context: Context, id: GlanceId) {

        provideContent {
            Content(context)
        }
    }


}

@GlanceComposable
@Composable
fun Content(context1: Context) {
    val glanceId = LocalGlanceId.current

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
        // matchData is still blank because the fetch itself failed (e.g. a backend error), not
        // because it hasn't run yet — without this branch that's indistinguishable from the
        // pending-first-fetch state and the widget shows a spinner forever.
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
        WithWidgetBackground(action = action) {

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
                            MatchWidgetContent(
                                this,
                                context1
                            )
                        }
                    }
                }

            }

        }
    }
}

@Composable
fun WithWidgetBackground(action: Action, content: @Composable () -> Unit) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = GlanceModifier.fillMaxSize().clickable(action)
        ) {
            Image(
                provider = ImageProvider(R.drawable.app_widget_bg),
                contentDescription = "Top Goal Keeper Area",
                contentScale = ContentScale.FillBounds
            )
        }
        content()
    }
}

@Composable
@GlanceComposable
fun CantShowContent(message: String? = null) {
    Column(
        modifier = GlanceModifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Background Images
        var reported by remember { mutableStateOf(false) }
        if (!reported) {
            Text(
                text = message.toStringOrEmpty(),
                modifier = GlanceModifier.padding(bottom = 4.dp),
                style = TextStyle(color = textColor)
            )
            Spacer(GlanceModifier.height(2.dp))
            Button(text = "Report", onClick = {
                reported = true
            }, style = TextStyle(color = textColor))
        } else {
            Text(
                text = "Thanks for reporting the issue. we will fix it asap.",
                style = TextStyle(color = textColor)
            )
        }
    }
}


@Composable
@GlanceComposable
fun LoadingContent() {
    Column(
        modifier = GlanceModifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = GlanceModifier.size(50.dp),
            color = ColorProvider(Color.White)
        )
    }
}


