package com.football.score.app.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.football.common.R
import com.football.common.result.Result
import com.football.model.Fixtures
import com.football.ui.MatchItem
import com.football.ui.stability.StableMatchUiModel
import com.football.ui.toUiModel
import dagger.hilt.android.AndroidEntryPoint
import designsystem.theme.FootballTheme
import kotlinx.coroutines.launch

/**
 * The widget's `android:configure` activity. The OS launches this automatically whenever a
 * widget is added the *system's* way (long-press home screen -> Widgets -> drag on) — the one
 * path that bypasses this app's own in-app pin flow (WidgetPinRequester, launched from a match's
 * detail screen) and therefore never tells the app which match to show. Without this, such a
 * widget's MATCH_ID stays "Unknown" forever and it's stuck on its loading state for good — see
 * WidgetRefreshScheduler/MatchUpdateWorker's `currentMatchId == "Unknown"` skip guard.
 *
 * `requestPinAppWidget` (the in-app flow) does NOT invoke this activity — it's designed for an
 * app that has already configured the widget itself, which is exactly what that flow's own
 * size-choice step does. So this activity only ever runs for the system-tray path.
 */
@AndroidEntryPoint
class WidgetConfigureActivity : ComponentActivity() {

    private val viewModel: WidgetConfigureViewModel by viewModels()
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Standard widget-configure contract: default to CANCELED so backing out of this screen
        // (rather than picking a match) tells the OS not to place the widget at all.
        setResult(Activity.RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val widgetType = resolveWidgetType(appWidgetId)

        setContent {
            FootballTheme {
                ConfigureWidgetScreen(
                    viewModel = viewModel,
                    onMatchSelected = { fixtureId ->
                        lifecycleScope.launch {
                            WidgetRefreshScheduler.seedConfiguredWidget(
                                context = applicationContext,
                                appWidgetId = appWidgetId,
                                matchId = fixtureId,
                                size = widgetType
                            )
                            setResult(Activity.RESULT_OK)
                            finish()
                        }
                    }
                )
            }
        }
    }

    private fun resolveWidgetType(appWidgetId: Int): String {
        val provider = AppWidgetManager.getInstance(this)
            .getAppWidgetInfo(appWidgetId)
            ?.provider
            ?.className
        return if (provider == "com.football.score.app.widget.reciever.ScoreSmallWidgetReceiver") {
            "small"
        } else {
            "big"
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ConfigureWidgetScreen(
    viewModel: WidgetConfigureViewModel,
    onMatchSelected: (String) -> Unit
) {
    val matches by viewModel.matches.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(id = R.string.configure_widget_title)) })
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val result = matches) {
                is Result.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is Result.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(id = R.string.configure_widget_error))
                    }
                }

                is Result.Success -> {
                    val fixtures = result.data
                    if (fixtures.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(stringResource(id = R.string.configure_widget_empty))
                        }
                    } else {
                        LazyColumn {
                            item {
                                Text(
                                    text = stringResource(id = R.string.configure_widget_subtitle),
                                    modifier = Modifier.padding(16.dp),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            items(fixtures) { fixture: Fixtures.Response ->
                                MatchItem(
                                    fixtureItem = StableMatchUiModel(fixture.toUiModel()),
                                    onFixtureClick = { clicked ->
                                        clicked.fixture?.id?.let { onMatchSelected(it.toString()) }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
