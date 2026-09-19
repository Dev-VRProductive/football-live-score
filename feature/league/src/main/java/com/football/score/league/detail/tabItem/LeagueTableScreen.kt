package com.football.score.league.detail.tabItem

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Standings
import com.football.model.navigation.TeamNav
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.ui.ItemError
import com.football.ui.TableListing
import designsystem.component.CommonPullToRefresh
import designsystem.component.TableLoading
import designsystem.theme.FootballTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun LeagueTableScreen(
    modifier: Modifier = Modifier,
    onTeamClick: (TeamNav) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {

    val coroutineScope = rememberCoroutineScope()
    var standingsResult by remember { mutableStateOf<Result<Standings>>(Result.Loading()) }
    var isRefreshing by remember { mutableStateOf(false) }
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val season = selectedYear.toStringOrEmpty()

    LaunchedEffect(Unit) {
        viewModel.logEvent(AnalyticsEvent.TabName.TABLE)
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            if (season.isNotEmpty()) {
                viewModel.getStanding(leagueId = viewModel.leagueId, season = season)
                    .collectLatest {
                        standingsResult = it
                        delay(1000)
                        isRefreshing = false
                    }
            } else {
                isRefreshing = false
            }
        }
    }

    LaunchedEffect(season) {
        if (season.isNotEmpty()) {
            standingsResult = Result.Loading()
            viewModel.getStanding(leagueId = viewModel.leagueId, season = season).collectLatest {
                standingsResult = it
            }
        }
    }
    @Composable
    fun LeagueTableError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
        ItemError(
            type = stringResource(R.string.league),
            item = stringResource(R.string.table),
            onRetry = onRetry,
            throwable = throwable
        )
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (standingsResult) {
            is Result.Error -> {
                LeagueTableError(
                    throwable = (standingsResult as Result.Error).exception,
                    onRetry = onRefresh
                )
            }

            is Result.Success -> {
                val standing = (standingsResult as Result.Success).data.response
                if (standing?.isNotEmpty() == true) {
                    TableListing(standing = standing, onTeamClick = onTeamClick)
                } else {
                    LeagueTableError(onRetry = onRefresh)
                }
            }

            is Result.Loading -> {
                TableLoading(
                    modifier = Modifier
                        .padding(5.dp) // Adjust size as needed
                )
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "LeagueTable Loading (Light)", showBackground = true)
@Preview(
    name = "LeagueTable Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun LeagueTableLoadingPreview() {
    FootballTheme {
        Surface {
            TableLoading(modifier = androidx.compose.ui.Modifier.padding(5.dp))
        }
    }
}
