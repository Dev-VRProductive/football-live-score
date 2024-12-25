package com.football.score.matches.ui.detail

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
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.football.common.extensions.formatTimeStamp
import com.football.common.extensions.isTimestampToday
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.data.util.MatchItem
import com.football.model.FixtureDetail
import com.football.model.Fixtures
import com.football.model.Team
import com.football.model.navigation.MatchNav
import com.football.model.navigation.PlayerNav
import com.football.score.matches.ui.detail.tabItem.EventScreen
import com.football.score.matches.ui.detail.tabItem.H2HScreen
import com.football.score.matches.ui.detail.tabItem.LineUpScreen
import com.football.score.matches.ui.detail.tabItem.PredictionScreen
import com.football.score.matches.ui.detail.tabItem.StatsScreen
import com.football.score.matches.ui.detail.tabItem.TableScreen
import com.football.ui.DevicePreviews
import com.football.ui.TimerWithFutureTimestamp
import designsystem.component.FootballTopAppBar
import designsystem.component.NiaBackground
import designsystem.component.NiaScrollableTabRow
import designsystem.component.NiaTab
import designsystem.icon.NiaIcons
import kotlinx.coroutines.flow.collectLatest


@OptIn(ExperimentalMaterial3Api::class)
@DevicePreviews
@Composable
fun MatchDetailScreen(
    modifier: Modifier = Modifier,
    fixture: MatchNav,
    onBack: (() -> Unit)? = null,
    onTeam: (Team) -> Unit,
    onFlagClick: ((FixtureDetail.Response.Teams.Away?) -> Unit)? = null,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    viewModel: MatchDetailViewModel = hiltViewModel()
) {

    viewModel.loadMatchDetails(fixture.id)

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopPolling()
        }
    }
    NiaBackground {

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            FixtureDetailScreen(
                matchNav = fixture,
                modifier = Modifier.align(Alignment.TopCenter),
                onFlagClick = onFlagClick,
                onBack = onBack,
                onFixtureClick = onFixtureClick,
                onPlayerClick = onPlayerClick,
                onTeam = onTeam
            )
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FixtureDetailScreen(
    matchNav: MatchNav,
    modifier: Modifier = Modifier,
    onFlagClick: ((FixtureDetail.Response.Teams.Away?) -> Unit)? = null,
    onBack: (() -> Unit)?,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onTeam: (Team) -> Unit,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()

) {
    val tabs = matchDetailViewModel.tabs.collectAsStateWithLifecycle(arrayListOf())


    Column(
        modifier = modifier
    ) {
        FixtureDetailAppBar(onBack, Modifier)
        FixtureHeader( matchNav,onFlagClick)
        if (tabs.value.size>1){
            FixturePage(matchNav, onPlayerClick, onFixtureClick, onTeam, tabs.value)
        }

    }
}

@Composable
private fun FixturePage(
    matchNav: MatchNav,
    onPlayerClick: (PlayerNav) -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onTeam: (Team) -> Unit,
    tabs: List<MatchItem>,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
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
    Column(Modifier) {
        NiaScrollableTabRow(
            modifier = Modifier, selectedTabIndex = tabIndex
        ) {
            tabs.forEachIndexed { index, title ->
                NiaTab(
                    selected = tabIndex == index,
                    onClick = { tabIndex = index },
                    text = stringResource(
                        id = title.res
                    )
                )
            }
        }
        HorizontalPager(
            state = pagerState, modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { index ->
            matchNav.id.apply {

                when (tabs[index]) {
                    MatchItem.EVENTS -> EventScreen(fixtureId = this)
                    MatchItem.PREDICTIONS -> PredictionScreen(fixtureId = this)
                    MatchItem.LINEUP -> LineUpScreen(
                        fixtureId = this,
                        onPlayerClick = onPlayerClick
                    )

                    MatchItem.TABLE -> TableScreen(onTeamClick = onTeam)
                    MatchItem.STATS -> StatsScreen(fixtureId = this)
                    MatchItem.H2H -> H2HScreen(
                        onFixtureClick = onFixtureClick
                    )

                }
            }
        }
    }
}


@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun FixtureDetailAppBar(onBack: (() -> Unit)?, modifier: Modifier) {

    FootballTopAppBar(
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
                    imageVector = Icons.Default.PushPin, modifier = Modifier
                        .padding(
                            start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp
                        )
                        .clickable {

                        }, contentDescription = "", tint = Color.White
                )

                Icon(
                    imageVector = NiaIcons.MoreVert, modifier = Modifier
                        .padding(
                            start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp
                        )
                        .clickable {

                        }, contentDescription = "", tint = Color.White

                )
            }

        },
        modifier = modifier.testTag("niaTopAppBar"),
    )
}

@Composable
private fun FixtureHeader(
    matchNav: MatchNav,
    onFlagClick: ((FixtureDetail.Response.Teams.Away?) -> Unit)?,
    matchDetailViewModel: MatchDetailViewModel= hiltViewModel()
) {
    var fixture by remember {
        mutableStateOf<FixtureDetail.Response?>(null)
    }
    LaunchedEffect(fixture) {
        matchDetailViewModel.matchDetails.collectLatest {
            when(it){
                is Result.Error -> {

                }
                is Result.Loading -> {

                }
                is Result.Success -> {
                    fixture = it.data

                }
            }
        }
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .wrapContentHeight()
    ) {

        Column(
            Modifier
                .weight(0.5f)
                .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
        ) {
            AsyncImage(model = matchNav.team1Logo.toStringOrEmpty(),
                contentDescription = "Away",
                modifier = Modifier
                    .size(40.dp)
                    .align(Alignment.CenterHorizontally)
                    .clickable {
                        onFlagClick?.invoke(fixture?.teams?.away)
                    })
            Spacer(modifier = Modifier.size(10.dp))
            Text(
                text =  matchNav.team1Name.toStringOrEmpty(),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                style = TextStyle(
                    color = Color.White, fontWeight = FontWeight.Bold
                )
            )
        }


        Spacer(modifier = Modifier.size(15.dp))
        Column(
            modifier = Modifier.weight(0.5f)
        ) {

            if(fixture!=null){
                fixture?.apply {

                    if (this.fixture?.status?.short.toStringOrEmpty() == "NS") {
                        this.fixture?.timestamp?.let {

                            if (it.isTimestampToday()) {
                                TimerWithFutureTimestamp(
                                    modifier = Modifier.fillMaxWidth(),
                                    it,
                                    timeZone = this.fixture?.timezone.toStringOrEmpty()
                                )
                            } else {
                                Text(
                                    text = this.fixture?.timestamp?.formatTimeStamp().toStringOrEmpty(),
                                    textAlign = TextAlign.Center,
                                    color = Color.White, // Text color
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = this.fixture?.status?.long.toStringOrEmpty(),
                                    color = Color.White, // Text color
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else if (this.goals != null && this.goals?.home != null && this.goals?.away != null) {
                        if (this.fixture?.status?.short.toStringOrEmpty() == "LIVE") {
                            Text(
                                text = stringResource(id = R.string.live),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Icon(
                                imageVector = Icons.Filled.Podcasts,
                                contentDescription = "Live",
                                tint = Color.Red,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                        Text(
                            text = "${this.goals?.home.toStringOrEmpty()} - ${this.goals?.away.toStringOrEmpty()}",
                            color = Color.White, textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.CenterHorizontally),
                            style = TextStyle(fontSize = 48.sp)
                        )
                        Spacer(modifier = Modifier.size(20.dp))
                        Text(
                            text = this.fixture?.status?.long.toStringOrEmpty(),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            fontSize = 14.sp
                        )
                    } else {
                        Text(
                            text = this.fixture?.status?.long.toStringOrEmpty(),
                            textAlign = TextAlign.Center,
                            color = Color.White, // Text color
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }else{
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(5.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }

        }
        Spacer(modifier = Modifier.size(15.dp))
        Column(
            modifier = (Modifier
                .weight(0.5f)
                .padding(end = 5.dp))
        ) {
            AsyncImage(model = matchNav.team2Logo.toStringOrEmpty(),
                contentDescription = "Away",
                modifier = Modifier
                    .size(40.dp)
                    .align(Alignment.CenterHorizontally)
                    .clickable {
                        onFlagClick?.invoke(fixture?.teams?.home)
                    })
            Spacer(modifier = Modifier.size(10.dp))
            Text(
                text = matchNav.team2Name.toStringOrEmpty(),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                style = TextStyle(
                    color = Color.White, fontWeight = FontWeight.Bold
                )

            )
        }


    }
}


