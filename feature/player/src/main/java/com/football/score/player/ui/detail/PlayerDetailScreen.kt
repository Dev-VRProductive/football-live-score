package com.football.score.player.ui.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.football.common.R
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toStringOrEmpty
import com.football.model.League
import com.football.model.navigation.PlayerNav
import com.football.network.BuildConfig
import com.football.score.player.ui.detail.tabItem.PlayerProfileScreen
import com.football.score.player.ui.detail.tabItem.PlayerStatsScreen
import com.football.score.player.ui.detail.tabItem.PlayerTransferScreen
import com.football.ui.FavUnFavBtn
import designsystem.component.FootballTopAppBar
import designsystem.component.NiaScrollableTabRow
import designsystem.component.NiaTab
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.icon.NiaIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerDetailScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onPlayerClick: ((PlayerNav) -> Unit),
    onLeagueClick: (League) -> Unit,
    viewModel: PlayerDetailViewModel = hiltViewModel()
) {

    val profileState = viewModel.profileState.collectAsStateWithLifecycle(initialValue = null)
    val selectedSeason = viewModel.selectedYear.collectAsStateWithLifecycle(initialValue = null)
    LaunchedEffect(viewModel.playerId) {
        viewModel.loadPlayerSeasons(viewModel.playerId)
    }
    LaunchedEffect(selectedSeason.value) {
        if (selectedSeason.value != null) {
            viewModel.loadProfileStats(viewModel.playerId.toInt(), selectedSeason.value.toIntOrDefault())
        }
    }
    viewModel.checkPlayerFollowing(if (BuildConfig.FLAVOR == "demo") "276" else viewModel.playerId)
    val isFollowing by viewModel.isPlayerFollowing.collectAsStateWithLifecycle(initialValue = false)
    val selectedYear = viewModel.selectedYear.collectAsStateWithLifecycle(null)
    val items = viewModel.seasons.collectAsStateWithLifecycle(arrayListOf())
    var leagueExpand by remember { mutableStateOf(false) }

    Column {
        FootballTopAppBar(
            title = {
                if (selectedYear.value != null) {
                    Box(Modifier.padding(8.dp)) {
                        Row(modifier = Modifier.clickable {
                            leagueExpand = !leagueExpand
                        }) {
                            Text(selectedYear.value.toStringOrEmpty(), color = Color.White, fontSize = 16.sp, modifier = Modifier.align(Alignment.CenterVertically))
                            Spacer(modifier = Modifier.size(4.dp))
                            Image(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                colorFilter = ColorFilter.tint(Color.White),
                                contentDescription = "League",
                                modifier = Modifier
                                    .align(Alignment.CenterVertically)
                            )
                        }

                        DropdownMenu(
                            expanded = leagueExpand,
                            onDismissRequest = { leagueExpand = false },
                            modifier = Modifier.wrapContentWidth()
                        ) {
                            items.value?.forEach { item ->
                                DropdownMenuItem(onClick = {
                                    leagueExpand = false
                                    if (item != null) {
                                        viewModel.updateSelectedYear(item)
                                    }
                                }, text = {
                                    Text(text = item.toStringOrEmpty())
                                })
                            }
                        }
                    }
                }
            },
            navigationIcon = {
                IconButton(onClick = {
                    onBack?.invoke()
                }) {
                    Icon(
                        imageVector = NiaIcons.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                    )
                }
            },
            actions = {
                Row {

                    FavUnFavBtn(onFollowClick = {
                        profileState.value?.player?.apply {
                            if (it) {
                                viewModel.removePlayerToFollowing(this)
                            } else {
                                viewModel.addPlayerToFollowing(this)
                            }
                        }

                    }, isFollowing = isFollowing, modifier = Modifier.align(Alignment.CenterVertically))
                    SmallSpace()
                }

            },
            modifier = modifier.testTag("niaTopAppBar"),
        )


        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            PlayerHeader(
              onPlayerClick = onPlayerClick, onLeagueClick = onLeagueClick
            )
        }
    }
}

@Composable
fun PlayerHeader(
    modifier: Modifier = Modifier,
    onLeagueClick: (League) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    viewModel: PlayerDetailViewModel = hiltViewModel()
) {
    val profileState = viewModel.profileState.collectAsStateWithLifecycle(initialValue = null)

    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(bottom = 10.dp,  start = 20.dp)
                .wrapContentHeight()
        ) {


            AsyncImage(
                model = viewModel.logo.toStringOrEmpty(),
                contentDescription = "Away",
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .align(Alignment.CenterVertically)
            )
            Spacer(modifier = Modifier.size(15.dp))
            Column(modifier = (Modifier.weight(0.5f))) {
                Text(
                    text = viewModel.name.toStringOrEmpty(),
                    textAlign = TextAlign.Center,
                    fontSize = 20.sp,
                    style = TextStyle(color = Color.White, fontWeight = FontWeight.Bold)

                )
                Spacer(modifier = Modifier.size(5.dp))
                val playerHeader = viewModel.teamName.ifEmpty {
                    profileState.value?.statistics?.firstOrNull()?.team?.name
                }
                Row(
                    modifier = Modifier
                ) {
                    SmallTeamIcon(
                        modifier = Modifier
                            .size(25.dp),
                        url = profileState.value?.statistics?.firstOrNull()?.team?.logo.toStringOrEmpty()
                    )
                    Text(
                        text = playerHeader.toStringOrEmpty(),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.CenterVertically).padding(5.dp),
                        style = TextStyle(fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Light)
                    )
                }

            }
        }


        var tabIndex by remember { mutableIntStateOf(0) }
        val tabs = listOf(
            stringResource(id = R.string.profile),
            stringResource(id = R.string.stats),
            stringResource(id = R.string.transfers),
        )
        val pagerState = rememberPagerState {
            tabs.size
        }
        LaunchedEffect(tabIndex) {
            pagerState.animateScrollToPage(tabIndex)
        }
        LaunchedEffect(pagerState) {
            // Collect from the a snapshotFlow reading the currentPage
            snapshotFlow { pagerState.currentPage }.collect { page ->
                // Do something with each page change, for example:
                // viewModel.sendPageSelectedEvent(page)
                when(page){
                    0->viewModel.logEvent("profile")
                    1->viewModel.logEvent("stats")
                    2->viewModel.logEvent("transfers")

                }
            }
        }
        LaunchedEffect(key1 = pagerState.currentPage) {
            tabIndex = pagerState.currentPage
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            NiaScrollableTabRow(selectedTabIndex = tabIndex) {
                tabs.forEachIndexed { index, title ->
                    NiaTab(
                        selected = tabIndex == index, onClick = { tabIndex = index }, text = title
                    )

                }
            }
            val id = profileState.value?.player?.id.toIntOrDefault()
            HorizontalPager(
                state = pagerState, modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { index ->
                when (index) {
                    0 -> PlayerProfileScreen()
                    1 -> PlayerStatsScreen()
                    2 -> PlayerTransferScreen(
                        onPlayerClick = onPlayerClick
                    )

                }
            }

        }
    }
}


