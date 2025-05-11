package com.football.score.app.widget.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceComposable
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.LocalGlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.football.common.extensions.getDeeplink
import com.football.common.result.Result
import com.football.data.Param
import com.football.datastore.keys.PreferencesKeys.MATCH_ID
import com.football.model.FixtureDetail
import com.football.score.app.MainActivity
import com.football.score.app.widget.AlarmHelper
import dagger.hilt.android.EntryPointAccessors
import designsystem.component.MatchMiniWidgetContent
import kotlinx.coroutines.runBlocking
import timber.log.Timber
import java.time.ZoneId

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
    val glanceId = LocalGlanceId.current
    val appWidgetEntryPoint = EntryPointAccessors.fromApplication(
        context1.applicationContext, MatchAppWidget.AppWidgetEntryPoint::class.java
    )
    val prefs = currentState<Preferences>()
    val matchId = prefs[MATCH_ID] ?: "Unknown"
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
                    val data = item.data as FixtureDetail.Response?
                    if (data != null) {

                        if (data.fixture?.status?.short == "FT" || data.fixture?.status?.long == "Match Finished") {
                            AlarmHelper.cancelAlarm(context1, matchId, "small")
                        }
                        // Match is ongoing or not started, continue with regular updates
                        val DEEPLINK = ActionParameters.Key<String>("deeplink")
                        MatchMiniWidgetContent(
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




