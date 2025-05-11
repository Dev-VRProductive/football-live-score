package com.football.score.app.widget.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.CircularProgressIndicator
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.Text
import com.football.common.R
import com.football.common.extensions.getDeeplink
import com.football.common.result.Result
import com.football.data.Param
import com.football.data.repository.match.MatchRepository
import com.football.datastore.keys.PreferencesKeys.MATCH_ID
import com.football.datastore.keys.PreferencesKeys.WIDGET_TYPE
import com.football.model.FixtureDetail
import com.football.score.app.MainActivity
import com.football.score.app.widget.AlarmHelper
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import designsystem.component.MatchWidgetContent
import designsystem.component.MinSpace
import kotlinx.coroutines.runBlocking
import timber.log.Timber
import java.time.ZoneId

class MatchAppWidget : GlanceAppWidget() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface AppWidgetEntryPoint {
        fun getRepository(): MatchRepository
    }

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
    val appWidgetEntryPoint = EntryPointAccessors.fromApplication(
        context1.applicationContext, MatchAppWidget.AppWidgetEntryPoint::class.java
    )
    val prefs = currentState<Preferences>()
    val matchId = prefs[MATCH_ID] ?: "Unknown"
    val widgetType = prefs[WIDGET_TYPE] ?: "Unknown"

    val repository = appWidgetEntryPoint.getRepository()
    val item = runBlocking {
        Timber.d("Starting to fetch data...")
        val hashMap = hashMapOf<String, Any>(
            Param.ID to matchId, Param.TIMEZONE to ZoneId.systemDefault()
        )
        val result = repository.getWidgetDetail(hashMap).response

        Timber.d("Data fetching result: $result")
        if (result?.isNotEmpty() == true) Result.Success(result.first()) else Result.Error(
            Throwable(
                "Error getting data"
            )
        )
    }

    GlanceTheme {
        when (item) {
            is Result.Error -> {
                Timber.e("Error getting the fixture ${item.exception}")
                CantShowContent()
            }

            is Result.Loading<*> -> {
                Timber.d("Loading data")
                LoadingContent()
            }

            is Result.Success<*> -> {
                if (item.data is FixtureDetail.Response) {
                    val data = item.data as FixtureDetail.Response
                    if (data != null) {
                        if (data.fixture?.status?.short == "FT" || data.fixture?.status?.long == "Match Finished") {
                            AlarmHelper.cancelAlarm(context1, matchId, widgetType)
                        }
                        val DEEPLINK = ActionParameters.Key<String>("deeplink")
                        MatchWidgetContent(
                            data, action = actionStartActivity<MainActivity>(
                                parameters = actionParametersOf(DEEPLINK to data.getDeeplink()),
                            ),
                            context1
                        )
                    } else {
                        CantShowContent()
                    }
                }
            }

        }
    }
}


@Composable
@GlanceComposable
fun CantShowContent() {
    Column(
        modifier = GlanceModifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Background Images
        Box(contentAlignment = Alignment.Center, modifier = GlanceModifier.fillMaxSize()) {
            Image(
                provider = ImageProvider(R.drawable.app_widget_bg),
                contentDescription = "Top Goal Keeper Area",
                contentScale = ContentScale.FillBounds
            )
        }
        var reported by mutableStateOf(false)
        if (!reported) {
            Text(text = "Can't Show Content")
            MinSpace()
            Button(text = "Report", onClick = {
                reported = true
            })
        } else {
            Text(text = "Thanks for reporting the issue. we will fix it asap.")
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
        CircularProgressIndicator(modifier = GlanceModifier.size(50.dp))
    }
}


