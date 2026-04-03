package com.football.score.teams.ui.detail.tabItem


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.football.analytics.AnalyticsEvent
import com.football.common.FixtureType
import com.football.common.R
import com.football.model.Fixtures
import com.football.score.matches.ui.list.MatchItem
import com.football.score.matches.ui.toUiModel
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.ItemError
import designsystem.component.BaseLayout
import designsystem.component.TeamMatchesLoading
import designsystem.theme.FootballTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.tooling.preview.Preview
import designsystem.F11Card

@Composable
fun TeamMatchesScreen(
    modifier: Modifier = Modifier,
    onFixtureClick: ((Fixtures.Response) -> Unit),
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    val lazyPagingItems = teamDetailViewModel.getMatches(teamDetailViewModel.teamDetailInfo.teamId)
        .collectAsLazyPagingItems()
    teamDetailViewModel.logEvent(AnalyticsEvent.TabName.MATCHES)
    var showEmptyView by remember { mutableStateOf(false) }
    BaseLayout {
        if (showEmptyView) {
            MatchError()
        }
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
                                fixtureItem = item.toUiModel(),
                                onFixtureClick = onFixtureClick,
                                teamId = teamDetailViewModel.teamDetailInfo.teamId,
                                fixtureType = FixtureType.TEAMS
                            )
                        }
                    }
                }
            }
            when (lazyPagingItems.loadState.append) {
                is LoadState.Loading -> {
                    items(20) {
                        Loading()
                    }
                }

                is LoadState.Error -> {
                    showEmptyView = true
                }

                is LoadState.NotLoading -> {
                    showEmptyView = false
                }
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
private fun MatchError() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
@Preview(name = "TeamMatches Loading (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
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

