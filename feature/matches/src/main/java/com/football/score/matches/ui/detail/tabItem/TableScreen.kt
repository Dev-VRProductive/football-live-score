package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.result.Result
import com.football.model.navigation.TeamNav
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.ItemError
import com.football.ui.SegmentedControl
import com.football.ui.TableListing
import designsystem.component.CommonPullToRefresh
import designsystem.component.TableLoading
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun TableScreen(
    modifier: Modifier = Modifier,
    onTeamClick: (TeamNav) -> Unit,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    val matchDetailsResult by matchDetailViewModel.matchDetails.collectAsStateWithLifecycle()
    val fixture = (matchDetailsResult as? Result.Success)?.data

    LaunchedEffect(Unit) {
        matchDetailViewModel.logEvent(AnalyticsEvent.TabName.TABLE)
    }

    val leagueId = fixture?.league?.id ?: 0
    val season = fixture?.league?.season ?: 0
    val fixtureTableResult by remember(leagueId, season) {
        if (leagueId > 0 && season > 0) {
            matchDetailViewModel.getStanding(leagueId, season)
        } else {
            flowOf(Result.Loading())
        }
    }.collectAsStateWithLifecycle(initialValue = Result.Loading())

    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchDetailViewModel.loadMatchDetailsOnce()
            delay(1000.milliseconds)
            isRefreshing = false
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (val result = fixtureTableResult) {
            is Result.Error -> {
                TableError(
                    onRetry = onRefresh,
                    throwable = result.exception
                )
            }

            is Result.Success -> {
                val schedule = result.data
                if (schedule.response?.isEmpty() == true) {
                    TableError(onRetry = onRefresh)
                } else {
                    TableListing(
                        standing = schedule.response,
                        onTeamClick = onTeamClick,
                        fixtureDetail = fixture,
                    )
                }
            }

            is Result.Loading -> {
                TableLoading(
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun TableError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
    ItemError(
        type = stringResource(R.string.match),
        item = stringResource(R.string.table),
        onRetry = onRetry,
        throwable = throwable
    )
}

@Preview
@Composable
fun SegmentedControlPreview() {
    var selectedOption by remember { mutableStateOf("") }
    val options = listOf(
        stringResource(id = R.string.short_form),
        stringResource(id = R.string.full_form),
        stringResource(id = R.string.form)
    )
    if (selectedOption.isEmpty()) {
        selectedOption = stringResource(R.string.short_form)
    }
    SegmentedControl(
        modifier = Modifier,
        options = options,
        selectedOption = selectedOption,
        onOptionSelected = { selectedOption = it })
}

