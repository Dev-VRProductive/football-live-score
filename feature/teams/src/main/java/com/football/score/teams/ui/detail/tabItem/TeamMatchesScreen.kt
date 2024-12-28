package com.football.score.teams.ui.detail.tabItem

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.common.FixtureType
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.FixtureH2H
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.ListItem
import com.football.model.navigation.MatchNav
import com.football.score.matches.ui.list.FixtureItems
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.component.CommonPullToRefresh
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun TeamMatchesScreen(
    modifier: Modifier = Modifier,
    teamId: String,
    onFixtureClick: ((Fixtures.Response) -> Unit),
    onLeagueClick: (League) -> Unit,
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }

    var teamMatchesResult by remember { mutableStateOf<Result<List<ListItem>>>(Result.Loading()) }
    val onRefresh: () -> Unit = {
        isRefreshing = false

    }
    LaunchedEffect(teamId) {
        // Initial fetch
        teamDetailViewModel.selectedYear.collectLatest {
            it?.let {
                teamDetailViewModel.getMatches(teamId, it).collectLatest {
                    teamMatchesResult = it
                }

            }
        }
    }


    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (teamMatchesResult) {
            is Result.Error -> {
                Error(errorType = ErrorType.MATCHES)
            }

            is Result.Success -> {
                val teamMatches = (teamMatchesResult as Result.Success).data
                if (teamMatches.isNotEmpty()) {
                    FixtureItems(
                        fixtures = teamMatches,
                        onFixtureClick = onFixtureClick,
                        teamId = teamId,
                        onLeagueClick = onLeagueClick,
                        fixtureType = FixtureType.TEAMS
                    )
                } else {
                    Error(errorType = ErrorType.MATCHES)
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}