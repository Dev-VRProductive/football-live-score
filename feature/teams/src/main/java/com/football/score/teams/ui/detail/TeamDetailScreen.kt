package com.football.score.teams.ui.detail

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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.football.model.Teams
import com.football.network.BuildConfig
import com.football.score.teams.ui.detail.tabItem.TeamMatchesScreen
import com.football.score.teams.ui.detail.tabItem.TeamSquadScreen
import com.football.score.teams.ui.detail.tabItem.TeamStatsScreen
import com.football.score.teams.ui.detail.tabItem.TeamTransferScreen
import com.football.ui.FollowingBtn
import designsystem.component.NiaScrollableTabRow
import designsystem.component.SmallSpace

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamDetailScreen(
    modifier: Modifier = Modifier,
    teamId: String = "",
    onBack: (() -> Unit)? = null,
    onFlagClick: ((String) -> Unit)? = null,
    onFixtureClick: (String) -> Unit,
    onLeagueClick: (String) -> Unit,
    onPlayerClick: (String, String) -> Unit,
    viewModel: TeamDetailViewModel = hiltViewModel()
) {
    viewModel.loadTeamLeagues(teamId)
    viewModel.checkTeamFollowing(if (BuildConfig.FLAVOR=="demo") "33" else teamId)
    val isFollowing by viewModel.isTeamFollowing.collectAsStateWithLifecycle(initialValue = false)

    var response by remember {
        mutableStateOf<Teams.Response?>(Teams.Response())
    }
    Column {
        CenterAlignedTopAppBar(
            title = { },
            navigationIcon = {
                IconButton(onClick = {
                    onBack?.invoke()
                }) {
                    Icon(
                        imageVector = NiaIcons.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            },
            actions = {
                Row {
                    FollowingBtn(onFollowClick = {
                            if (it) {
                                response?.team?.let { viewModel.removeTeamToFollowing(it) }
                            } else {
                                response?.team?.let { viewModel.addTeamToFollowing(it) }
                            }
                    }, isFollowing = isFollowing)
                    SmallSpace()
                }

            },
            modifier = modifier.testTag("niaTopAppBar"),
        )
        val fixtures by viewModel.getTeam(teamId).collectAsState(initial = Result.Loading())
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            when (fixtures) {
                is Result.Error -> {
                    TeamHeader(
                        teamItem = null,
                        onFixtureClick = onFixtureClick,
                        onPlayerClick = onPlayerClick,
                        onLeagueClick = onLeagueClick
                    )
                }

                is Result.Success -> {

                    response = (fixtures as Result.Success).data.response.firstOrNull()
                    TeamHeader(
                        teamItem = response,
                        onFixtureClick = onFixtureClick,
                        onPlayerClick = onPlayerClick,
                        onLeagueClick = onLeagueClick
                    )
                }

                is Result.Loading -> {

                }
            }
        }
    }
}

@Composable
fun TeamHeader(
    modifier: Modifier = Modifier,
    teamItem: Teams.Response?,
    onFixtureClick: (String) -> Unit,
    onPlayerClick: (String, String) -> Unit,
    onLeagueClick: (String) -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(bottom = 10.dp, top = 10.dp, start = 20.dp)
                .wrapContentHeight()
        ) {

            AsyncImage(
                model = teamItem?.team?.logo.toStringOrEmpty(),
                contentDescription = "Away",
                modifier = Modifier
                    .size(50.dp)
                    .align(Alignment.CenterVertically)
            )
            Spacer(modifier = Modifier.size(15.dp))
            Column(modifier = (Modifier.weight(0.5f))) {
                Text(
                    text = teamItem?.team?.name.toStringOrEmpty(),
                    textAlign = TextAlign.Center,
                    fontSize = 22.sp
                )
                Spacer(modifier = Modifier.size(5.dp))
                Text(
                    text = teamItem?.team?.country.toStringOrEmpty(), textAlign = TextAlign.Center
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
                    Tab(
                        text = { Text(title, fontSize = 12.sp) },
                        selected = tabIndex == index,
                        onClick = { tabIndex = index },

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
                        teamId = teamItem?.team?.id ?: -1,
                        onFixtureClick = onFixtureClick,
                        onLeagueClick = onLeagueClick
                    )

                    1 -> TeamStatsScreen(teamId = teamItem?.team?.id ?: -1)
                    2 -> TeamTransferScreen(
                        teamId = teamItem?.team?.id ?: -1, onPlayerClick = onPlayerClick
                    )

                    3 -> TeamSquadScreen(
                        teamId = teamItem?.team?.id ?: -1, onPlayerClick = onPlayerClick
                    )

                }
            }

        }
    }
}


