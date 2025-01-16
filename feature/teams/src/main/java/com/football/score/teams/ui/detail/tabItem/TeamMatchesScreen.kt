package com.football.score.teams.ui.detail.tabItem


import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.football.analytics.AnalyticsEvent
import com.football.common.FixtureType
import com.football.common.R
import com.football.model.Fixtures
import com.football.score.matches.ui.list.MatchItem
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.ItemError
import designsystem.component.BaseLayout

@Composable
fun TeamMatchesScreen(
    modifier: Modifier = Modifier,
    onFixtureClick: ((Fixtures.Response) -> Unit),
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    val lazyPagingItems = teamDetailViewModel.getMatches(teamDetailViewModel.teamDetailInfo.teamId).collectAsLazyPagingItems()
    teamDetailViewModel.logEvent(AnalyticsEvent.TabName.MATCHES)
    BaseLayout{
        LazyColumn(Modifier.fillMaxSize()) {
            items(lazyPagingItems.itemCount) { index ->
                val item = lazyPagingItems[index]
                item?.let {
                    if (item is Fixtures.Response) {
                        MatchItem(
                            fixtureItem = item,
                            onFixtureClick = onFixtureClick,
                            teamId = teamDetailViewModel.teamDetailInfo.teamId,
                            fixtureType = FixtureType.TEAMS
                        )
                    }
                }
            }
            when (lazyPagingItems.loadState.append) {
                is LoadState.Loading -> {
                    item { CircularProgressIndicator(modifier = Modifier.padding(16.dp)) }
                }

                is LoadState.Error -> {
                    item {
                        MatchError()
                    }
                }

                else -> {}
            }
        }
    }

}
@Composable
private fun MatchError() {
    ItemError(
        type =stringResource(R.string.team),
        item = stringResource(R.string.matches)
    )
}
