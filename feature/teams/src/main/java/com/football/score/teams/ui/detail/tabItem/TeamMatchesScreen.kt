package com.football.score.teams.ui.detail.tabItem


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.football.analytics.AnalyticsEvent
import com.football.common.FixtureType
import com.football.common.R
import com.football.model.Fixtures
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.ItemError
import com.football.ui.MatchItem
import com.football.ui.stability.StableMatchUiModel
import com.football.ui.toUiModel
import designsystem.F11Card
import designsystem.component.BaseLayout
import designsystem.component.TeamMatchesLoading
import designsystem.theme.FootballTheme

@Composable
fun TeamMatchesScreen(
    modifier: Modifier = Modifier,
    onFixtureClick: ((Fixtures.Response) -> Unit),
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    val lazyPagingItems = teamDetailViewModel.getMatches(teamDetailViewModel.teamDetailInfo.teamId)
        .collectAsLazyPagingItems()
    teamDetailViewModel.logEvent(AnalyticsEvent.TabName.MATCHES)
    BaseLayout {
        LazyColumn(Modifier.fillMaxSize()) {

            items(lazyPagingItems.itemCount) { index ->
                val item = lazyPagingItems[index]
                item?.let {
                    if (item is Fixtures.Response) {
                        F11Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            MatchItem(
                                fixtureItem = StableMatchUiModel(item.toUiModel()),
                                onFixtureClick = onFixtureClick,
                                teamId = teamDetailViewModel.teamDetailInfo.teamId,
                                fixtureType = FixtureType.TEAMS
                            )
                        }
                    }
                }
            }

            // Initial load: was never checked before, so the tab showed nothing at all
            // (no skeleton, no spinner) for however long the first page took to arrive.
            when (lazyPagingItems.loadState.refresh) {
                is LoadState.Loading -> {
                    items(8) {
                        Loading()
                    }
                }

                is LoadState.Error -> {
                    item { MatchError(Modifier.fillParentMaxSize()) }
                }

                is LoadState.NotLoading -> {
                    if (lazyPagingItems.itemCount == 0) {
                        item { MatchError(Modifier.fillParentMaxSize()) }
                    }
                }
            }

            when (lazyPagingItems.loadState.append) {
                is LoadState.Loading -> {
                    items(4) {
                        Loading()
                    }
                }

                is LoadState.Error -> {
                    item { MatchError(Modifier.fillParentMaxSize()) }
                }

                is LoadState.NotLoading -> {}
            }
        }
    }

}

@Composable
private fun Loading() {
    TeamMatchesLoading(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(5.dp) // Adjust size as needed
    )
}

@Composable
private fun MatchError(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        ItemError(
            type = stringResource(R.string.team),
            item = stringResource(R.string.matches)
        )
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "TeamMatches Loading (Light)", showBackground = true)
@Preview(
    name = "TeamMatches Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun TeamMatchesLoadingPreview() {
    FootballTheme {
        Surface {
            designsystem.component.BaseLayout {
                Loading()
            }
        }
    }
}

