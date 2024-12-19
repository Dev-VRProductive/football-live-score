package com.football.score.league.detail

import android.util.Log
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.data.util.LeagueSeasonItem
import com.football.model.Leagues
import com.football.model.Teams
import com.football.network.BuildConfig
import com.football.score.league.detail.tabItem.InjuriesScreen
import com.football.score.league.detail.tabItem.LeagueMatchesScreen
import com.football.score.league.detail.tabItem.LeaguePlayersScreen
import com.football.score.league.detail.tabItem.OddsScreen
import com.football.score.league.detail.tabItem.StandingScreen
import com.football.score.league.detail.tabItem.TopAssistsScreen
import com.football.score.league.detail.tabItem.TopRedCardScreen
import com.football.score.league.detail.tabItem.TopScoresScreen
import com.football.score.league.detail.tabItem.TopYellowScreen
import com.football.ui.Error
import com.football.ui.FollowingBtn
import designsystem.component.NiaScrollableTabRow
import designsystem.component.SmallSpace
import designsystem.icon.NiaIcons


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeagueDetailScreen(
    modifier: Modifier = Modifier,
    leagueId: String,
    onBack: (() -> Unit)? = null,
    onPlayerClick: ((String, String) -> Unit),
    onFixtureClick: (String) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {
    var leagueExpand by remember { mutableStateOf(false) }
    val selectedYear = viewModel.selectedYear.collectAsStateWithLifecycle(0)
    viewModel.checkTeamFollowing(if (BuildConfig.FLAVOR=="demo") "39" else leagueId)
    val isFollowing by viewModel.isTeamFollowing.collectAsStateWithLifecycle(initialValue = false)

    var response by remember {
        mutableStateOf<Leagues.Response?>(Leagues.Response())
    }
    val items = arrayListOf<Int>()
    Column {
        TopAppBar(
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
                        items.forEach { item ->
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
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            },
            actions = {
                Row {
                    FollowingBtn(onFollowClick = {
                        if (it) {
                            response?.league?.let { viewModel.removeLeagueToFollowing(it) }
                        } else {
                            response?.league?.let { viewModel.addLeagueToFollowing(it) }
                        }
                    }, isFollowing = isFollowing)
                    SmallSpace()
                }
            },
            modifier = modifier.testTag("niaTopAppBar"),
        )
        val fixtures by viewModel.getLeagueById(leagueId.toInt())
            .collectAsState(initial = Result.Loading())
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            when (fixtures) {
                is Result.Error -> {
                    Log.e(
                        "Tab1Content: ",
                        (fixtures as Result.Error).exception?.localizedMessage.toStringOrEmpty()
                    )
                    Error(modifier = Modifier.align(Alignment.Center))
                }

                is Result.Success -> {
                    val leagues = (fixtures as Result.Success).data.response
                    if ((leagues)?.isEmpty() == true) {
                        Error()

                    } else {
                        val league = leagues?.first()
                        response=league
                        if (league?.seasons?.isEmpty() == true) {
                            return
                        }
                        league?.seasons?.map {
                            items.add(it?.year ?: 0)
                        }
                        viewModel.updateSelectedYear(
                            league?.seasons?.first()?.year ?: 0
                        )

                        LeagueHeader(
                            leagueId = leagueId,
                            leagueItem = league,
                            onFixtureClick = onFixtureClick,
                            onPlayerClick = onPlayerClick,
                            leagueDetailViewModel = viewModel
                        )
                    }
                    //}
                }

                is Result.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }
        }
    }
}

@Composable
fun LeagueHeader(
    modifier: Modifier = Modifier,
    leagueId: String,
    leagueItem: Leagues.Response?,
    onFixtureClick: (String) -> Unit,
    onPlayerClick: (String, String) -> Unit,
    leagueDetailViewModel: LeagueDetailViewModel
) {
    var tabs by remember {
        mutableStateOf(listOf<LeagueSeasonItem>())
    }
    val selectedYear = leagueDetailViewModel.selectedYear.collectAsStateWithLifecycle(0)

    LaunchedEffect(key1 = selectedYear.value) {
        leagueDetailViewModel.getLeagueTabs()?.let {
            tabs = it
        }
    }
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
            leagueItem?.apply {

                AsyncImage(
                    model = league?.logo.toStringOrEmpty(),
                    contentDescription = "Away",
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .align(Alignment.CenterVertically)
                )
                Spacer(modifier = Modifier.size(15.dp))
                Column(modifier = (Modifier.weight(0.5f))) {
                    Text(
                        text = league?.name.toStringOrEmpty(),
                        textAlign = TextAlign.Center,
                        fontSize = 22.sp
                    )
                    Spacer(modifier = Modifier.size(5.dp))
                    Text(
                        text = country?.name.toStringOrEmpty(),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(2.dp),
                        style = TextStyle(fontSize = 13.sp, color = Color.White)
                    )
                    Spacer(modifier = Modifier.size(5.dp))

                }
            }


        }

        var tabIndex by remember { mutableIntStateOf(0) }

        val pagerState = rememberPagerState {
            tabs.size
        }
        LaunchedEffect(tabIndex) {
            pagerState.animateScrollToPage(tabIndex)
        }
        LaunchedEffect(key1 = pagerState.currentPage) {
            tabIndex = pagerState.currentPage
        }
        if (tabs.isNotEmpty()) {

            Column(modifier = Modifier.fillMaxWidth()) {
                NiaScrollableTabRow(selectedTabIndex = tabIndex) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            text = { Text(stringResource(id = title.res), fontSize = 14.sp) },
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
                    when (tabs.get(index)) {
                        LeagueSeasonItem.FIXTURES -> {
                            LeagueMatchesScreen(
                                leagueId = leagueId,
                                season = selectedYear.value.toStringOrEmpty(),
                                onFixtureClick = onFixtureClick
                            )

                        }

                        LeagueSeasonItem.STANDINGS -> StandingScreen(
                            leagueId = leagueId, season = selectedYear.value.toStringOrEmpty()
                        )

                        LeagueSeasonItem.PLAYERS -> {
                            LeaguePlayersScreen(
                                leagueId = leagueId,
                                season = selectedYear.value.toStringOrEmpty(),
                                onPlayerClick = onPlayerClick
                            )
                        }
                        LeagueSeasonItem.TOP_SCORERS -> TopScoresScreen(
                            leagueId = leagueId, season = selectedYear.value.toStringOrEmpty()
                        )

                        LeagueSeasonItem.TOP_ASSISTS -> TopAssistsScreen(
                            leagueId = leagueId, season = selectedYear.value.toStringOrEmpty()
                        )

                        LeagueSeasonItem.TOP_YELLOW_CARDS -> TopYellowScreen(
                            leagueId = leagueId, season = selectedYear.value.toStringOrEmpty()
                        )

                        LeagueSeasonItem.TOP_RED_CARDS -> TopRedCardScreen(
                            leagueId = leagueId, season = selectedYear.value.toStringOrEmpty()
                        )

                        LeagueSeasonItem.INJURIES -> InjuriesScreen(
                            leagueId = leagueId, season = selectedYear.value.toStringOrEmpty()
                        )

                        LeagueSeasonItem.PREDICTIONS -> {}
                        LeagueSeasonItem.ODDS -> OddsScreen(
                            leagueId = leagueId, season = selectedYear.value.toStringOrEmpty()
                        )
                    }
                }

            }
        }
    }
}

