package com.football.score.league.detail.tabItem

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.analytics.AnalyticsEvent
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Standings
import com.football.model.Team
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.score.matches.ui.detail.tabItem.TableListing
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.component.CommonPullToRefresh
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun LeagueTableScreen(
    modifier: Modifier = Modifier,
    onTeamClick: (Team) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {

    val coroutineScope = rememberCoroutineScope()
    var standingsResult by remember { mutableStateOf<Result<Standings>>(Result.Loading()) }
    var isRefreshing by remember { mutableStateOf(false) }
    val season = viewModel.selectedYear.collectAsState().value.toStringOrEmpty()
    viewModel.logEvent(AnalyticsEvent.TabName.TABLE)

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            viewModel.getStanding(leagueId = viewModel.leagueId.toInt(), season = season.toInt()).collectLatest {
                standingsResult = it
                delay(1000)
                isRefreshing = false
            }
        }
    }

    LaunchedEffect(season) {
        viewModel.getStanding(leagueId = viewModel.leagueId.toInt(), season = season.toInt()).collectLatest {
            standingsResult = it
        }
    }
    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (standingsResult) {
            is Result.Error -> {
                Error()
            }

            is Result.Success -> {
                val standing = (standingsResult as Result.Success).data.response
                if (standing?.isNotEmpty() == true){
                    TableListing(standing = standing, onTeamClick = onTeamClick)
                }else{
                    Error(errorType = ErrorType.TABLES)
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}
