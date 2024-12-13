package com.football.score.player.ui.detail.tabItem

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
import com.football.common.result.Result
import com.football.model.Fixtures
import com.football.model.ListItem
import com.football.score.matches.ui.list.FixtureItems
import com.football.score.player.ui.detail.PlayerDetailViewModel
import com.football.ui.Error
import designsystem.component.CommonPullToRefresh
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun PlayerMatchesScreen(
    modifier: Modifier = Modifier, teamId: Int, onFixtureClick: ((String) -> Unit), onLeagueClick: ((String) -> Unit), teamDetailViewModel: PlayerDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }

    var playerMatches by remember { mutableStateOf<Result<List<ListItem>>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            teamDetailViewModel.getMatches(teamId).collectLatest {
                playerMatches = it
                delay(1000)
                isRefreshing = false
            }
        }
    }
    LaunchedEffect(playerMatches) {
        // Initial fetch
        teamDetailViewModel.getMatches(teamId).collectLatest {
            playerMatches = it
        }
    }


    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (playerMatches) {
            is Result.Error -> {
                Error()
            }

            is Result.Success -> {
                val matches = (playerMatches as Result.Success).data
                if (matches.isNotEmpty()){
                    FixtureItems(
                        fixtures = matches,
                        onFixtureClick =onFixtureClick, teamId = teamId, onLeagueClick = onLeagueClick
                    )
                }else{
                    Error()
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}