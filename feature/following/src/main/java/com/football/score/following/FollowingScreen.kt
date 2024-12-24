package com.football.score.following

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.football.common.R
import com.football.score.following.ui.FollowingLeague
import com.football.score.following.ui.FollowingPlayer
import com.football.score.following.ui.FollowingTeam
import designsystem.component.NiaScrollableTabRow
import designsystem.component.NiaTab
import designsystem.component.NiaTabRow
import designsystem.theme.FootballTheme

@Composable
fun FollowingScreen(modifier: Modifier = Modifier) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(id = R.string.leagues),
        stringResource(id = R.string.players),
        stringResource(id = R.string.teams),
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
                    selected = tabIndex == index,
                    onClick = { tabIndex = index },
                    text = title
                )
            }
        }
        HorizontalPager(
            state = pagerState, modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { index ->
            when (index) {
                0 -> FollowingLeague()
                1 -> FollowingPlayer()
                2 -> FollowingTeam()

            }
        }


    }
}