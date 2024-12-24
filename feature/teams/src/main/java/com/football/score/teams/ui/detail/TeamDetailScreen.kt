package com.football.score.teams.ui.detail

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import designsystem.icon.NiaIcons
import com.football.common.R
import com.football.model.FixtureDetail
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.Teams
import com.football.network.BuildConfig
import com.football.score.teams.ui.detail.tabItem.TeamMatchesScreen
import com.football.score.teams.ui.detail.tabItem.TeamSquadScreen
import com.football.score.teams.ui.detail.tabItem.TeamStatsScreen
import com.football.score.teams.ui.detail.tabItem.TeamTransferScreen
import com.football.ui.FollowingBtn
import designsystem.component.FootballTopAppBar
import designsystem.component.NiaScrollableTabRow
import designsystem.component.NiaTab
import designsystem.component.SmallSpace
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamDetailScreen(
    modifier: Modifier = Modifier,
    teamId: String = "",
    logo:String="",
    name:String="",
    onBack: (() -> Unit)? = null,
    onFlagClick: ((String) -> Unit)? = null,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    onPlayerClick: (String, String) -> Unit,
    onTeamSearch: (String) -> Unit,
    viewModel: TeamDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(teamId) {
        viewModel.loadTeamLeagues(teamId)
        viewModel.checkTeamFollowing(if (BuildConfig.FLAVOR == "demo") "33" else teamId)

    }
    val selectedYear = viewModel.selectedYear.collectAsStateWithLifecycle(2024)

    val isFollowing by viewModel.isTeamFollowing.collectAsStateWithLifecycle(initialValue = false)

    var leagueExpand by remember { mutableStateOf(false) }
    val items = viewModel.seasons.collectAsStateWithLifecycle(arrayListOf())
    val teamInfo by viewModel.teamInfo.collectAsStateWithLifecycle(initialValue = Teams.Response())

    Column {
        FootballTopAppBar(
            title = {
                Box(Modifier.padding(8.dp)) {
                    Row(modifier = Modifier.clickable {
                        leagueExpand = !leagueExpand
                    }) {
                        Text(selectedYear.value.toStringOrEmpty(), color = Color.White)
                        Spacer(modifier = Modifier.size(4.dp))
                        Image(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            colorFilter = ColorFilter.tint(Color.White),
                            contentDescription = "League",
                            modifier = Modifier
                                .size(15.dp)
                                .align(Alignment.CenterVertically)
                        )
                    }

                    DropdownMenu(
                        expanded = leagueExpand,
                        onDismissRequest = { leagueExpand = false },
                        modifier = Modifier.width(200.dp)
                    ) {
                        items.value.forEach { item ->
                            DropdownMenuItem(onClick = {
                                leagueExpand = false
                                viewModel.updateSelectedYear(item)
                            }, text = {
                                Text(text = item.toStringOrEmpty())
                            })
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
                    Icon(
                        imageVector = NiaIcons.Search,
                        modifier = Modifier
                            .padding(
                                start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp
                            ).align(Alignment.CenterVertically)
                            .clickable {
                                onTeamSearch.invoke("Teams")
                            },
                        contentDescription = ""
                        , tint = Color.White
                    )
                    FollowingBtn(onFollowClick = {
                        if (it) {
                            teamInfo?.team?.let { viewModel.removeTeamToFollowing(it) }
                        } else {
                            teamInfo?.team?.let { viewModel.addTeamToFollowing(it) }
                        }
                    }, isFollowing = isFollowing)
                    SmallSpace()
                }

            },
            modifier = modifier.testTag("niaTopAppBar"),
        )
        TeamHeader(
            name = name,
            logo = logo,
            onFixtureClick = onFixtureClick,
            onPlayerClick = onPlayerClick,
            onLeagueClick = onLeagueClick
        )
    }
}

@Composable
fun TeamHeader(
    modifier: Modifier = Modifier,
    name:String,
    logo: String,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onPlayerClick: (String, String) -> Unit,
    onLeagueClick: (League) -> Unit,
    viewModel: TeamDetailViewModel= hiltViewModel()
) {
    val teamInfo by viewModel.teamInfo.collectAsStateWithLifecycle(initialValue = Teams.Response())

    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(bottom = 10.dp, top = 10.dp, start = 20.dp)
                .wrapContentHeight()
        ) {

            AsyncImage(
                model = logo,
                contentDescription = "Away",
                modifier = Modifier
                    .size(50.dp)
                    .align(Alignment.CenterVertically)
            )
            Spacer(modifier = Modifier.size(15.dp))
            Column(modifier = (Modifier.weight(0.5f))) {
                Text(
                    text = name,
                    textAlign = TextAlign.Center,
                    fontSize = 22.sp,
                    style = TextStyle(color = Color.White, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.size(5.dp))
                Text(
                    text = teamInfo?.team?.country.toStringOrEmpty(), textAlign = TextAlign.Center
                    , color = Color.White
                )
                Spacer(modifier = Modifier.size(5.dp))

            }


        }

        var tabIndex by remember { mutableIntStateOf(0) }
        val tabs = listOf(
            //  stringResource(id = R.string.overview),
            stringResource(id = R.string.matches),
            stringResource(id = R.string.stats),
            stringResource(id = R.string.transfers),
            stringResource(id = R.string.squad)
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
        Column(modifier = Modifier.fillMaxWidth()) {
            NiaScrollableTabRow(selectedTabIndex = tabIndex) {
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
                    // 0 -> TeamOverviewScreen(teamId = teamItem.team?.id?:-1)
                    0 -> TeamMatchesScreen(
                        teamId = teamInfo?.team?.id ?: -1,
                        onFixtureClick = onFixtureClick,
                        onLeagueClick = onLeagueClick
                    )

                    1 -> TeamStatsScreen(teamId = teamInfo?.team?.id ?: -1)
                    2 -> TeamTransferScreen(
                        teamId = teamInfo?.team?.id ?: -1, onPlayerClick = onPlayerClick
                    )

                    3 -> TeamSquadScreen(
                        teamId = teamInfo?.team?.id ?: -1, onPlayerClick = onPlayerClick
                    )

                }
            }

        }
    }
}


