package com.football.score.league.detail.tabItem

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent.TabName.Companion.PLAYER_STATS
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.ItemError
import designsystem.component.BaseLayout

@Composable
fun LeaguePlayerStatsScreen(
    modifier: Modifier = Modifier,
    leagueDetailViewModel: LeagueDetailViewModel = hiltViewModel()
) {
    leagueDetailViewModel.logEvent(PLAYER_STATS)
    LaunchedEffect(leagueDetailViewModel.selectedYear) {
        leagueDetailViewModel.selectedYear.value?.let {
            leagueDetailViewModel.getPlayerStats(leagueId = leagueDetailViewModel.leagueId, season =it )
        }
    }
    val profileState =  leagueDetailViewModel.profileState.collectAsStateWithLifecycle(null)

    BaseLayout{
        if (profileState.value?.isNotEmpty() == false){
            ItemError(
                type =stringResource(R.string.league),
                item = stringResource(R.string.player_stats)
            )
        }else{
            LazyColumn {
                profileState.value?.apply {
                    items(this){item->
                        Text(item?.player?.name.toStringOrEmpty())
                    }
                }
            }
        }
    }
}