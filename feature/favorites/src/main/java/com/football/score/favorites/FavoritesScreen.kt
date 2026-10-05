package com.football.score.favorites

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.football.common.R
import com.football.model.League
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.score.favorites.ui.FavoritesLeague
import com.football.score.favorites.ui.FavoritesTeam
import com.football.score.favorites.ui.FollowingPlayer
import designsystem.component.NiaTab
import designsystem.component.NiaTabRow
import designsystem.component.NotificationsOffCard
import designsystem.component.rememberEnableNotifications
import designsystem.component.rememberNotificationsEnabled
import designsystem.theme.FootballTheme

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
    val notificationsEnabled = rememberNotificationsEnabled()
    val enableNotifications = rememberEnableNotifications()

    Column(modifier = Modifier.fillMaxSize()) {
        if (!notificationsEnabled) {
            NotificationsOffCard(
                onTurnOn = enableNotifications,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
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

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Favorites (Light)", showBackground = true)
@Preview(
    name = "Favorites (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun FavoritesScreenPreview() {
    FootballTheme {
        Surface {
            // Show a tab row as skeleton since callbacks cannot be previewed directly
            androidx.compose.foundation.layout.Column(modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
                NiaTabRow(selectedTabIndex = 0) {
                    listOf("Leagues", "Teams", "Players").forEachIndexed { index, title ->
                        NiaTab(selected = index == 0, onClick = {}, text = title)
                    }
                }
            }
        }
    }
}