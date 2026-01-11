package com.football.score.league.detail.tabItem

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.football.analytics.AnalyticsEvent
import com.football.common.FixtureType
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Fixtures
import com.football.model.ListItem
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.score.matches.ui.list.FixtureItems
import com.football.ui.ItemError
import designsystem.component.CommonPullToRefresh
import designsystem.component.ShimmerLoading
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LeagueMatchesScreen(
    modifier: Modifier = Modifier,
    viewModel: LeagueDetailViewModel = hiltViewModel(),
    onFixtureClick: (Fixtures.Response) -> Unit
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var fixtures by remember { mutableStateOf<Result<List<ListItem>>>(Result.Loading()) }
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val season = selectedYear.toStringOrEmpty()
    
    LaunchedEffect(Unit) {
         viewModel.logEvent(AnalyticsEvent.TabName.MATCHES)
    }

    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(season) {
        // Initial fetch
        if (season.isNotEmpty()) {
            fixtures = Result.Loading()
            viewModel.getMatches(leagueId = viewModel.leagueId, season = season).collectLatest {
                fixtures = it
            }
        }
    }
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            if (season.isNotEmpty()) {
                viewModel.getMatches(leagueId = viewModel.leagueId, season = season)
                    .collectLatest {
                        fixtures = it
                        delay(1000)
                        isRefreshing = false
                    }
            } else {
                 isRefreshing = false
            }
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (fixtures) {
            is Result.Error -> {
                MatchError(throwable = (fixtures as Result.Error).exception, onRetry = onRefresh)
            }

            is Result.Success -> {
                val matches = (fixtures as Result.Success).data
                if (matches.isNotEmpty()) {
                    FixtureItems(
                        fixtures = matches, onFixtureClick = onFixtureClick,
                        onLeagueClick = {
                        }, fixtureType = FixtureType.LEAGUES
                    )
                } else {
                    MatchError(onRetry = onRefresh)
                }
            }

            is Result.Loading -> {
                ShimmerLoading(
                    modifier = Modifier
                        .size(Dp.Infinity, 100.dp)
                        .padding(5.dp) // Adjust size as needed
                )
            }
        }
    }
}

@Composable
private fun MatchError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
    ItemError(
        type = stringResource(R.string.league),
        item = stringResource(R.string.match),
        onRetry = onRetry,
        throwable = throwable
    )
}

