package com.football.score.favorites

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.football.common.R
import com.football.model.League
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.score.favorites.ui.FavoritesLeague
import com.football.score.favorites.ui.FavoritesTeam
import com.football.score.favorites.ui.FollowingPlayer
import designsystem.component.NiaTab
import designsystem.component.NiaTabRow

@Composable
fun FavoritesScreen(
    modifier: Modifier = Modifier,
    onLeagueClick: (League) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onTeamClick: (TeamNav) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(id = R.string.leagues),
        stringResource(id = R.string.teams),
        stringResource(id = R.string.players),
    )
    val pagerState = rememberPagerState {
        tabs.size
    }
    LaunchedEffect(tabIndex) {
        pagerState.animateScrollToPage(tabIndex)
    }
    LaunchedEffect(key1 = pagerState.currentPage) {
        tabIndex = pagerState.currentPage
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NiaTabRow(selectedTabIndex = tabIndex) {
            tabs.forEachIndexed { index, title ->
                NiaTab(
                    selected = tabIndex == index, onClick = { tabIndex = index }, text = title
                )
            }
        }
        HorizontalPager(
            state = pagerState, modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { index ->
            when (index) {
                0 -> FavoritesLeague(onLeagueClick = onLeagueClick)
                1 -> FavoritesTeam(onTeamClick = onTeamClick)
                2 -> FollowingPlayer(onPlayerClick = onPlayerClick)
            }
        }


    }
}