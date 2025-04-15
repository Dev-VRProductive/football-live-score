package com.football.score.matches.ui.detail

import androidx.compose.foundation.background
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.R
import com.football.common.extensions.canShowElapsedTime
import com.football.common.extensions.formatTimeStamp
import com.football.common.extensions.getLocalizedFixtureStatus
import com.football.common.extensions.isTimestampToday
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toStringOrHypen
import com.football.common.result.Result
import com.football.data.util.MatchItem
import com.football.model.FixtureDetail
import com.football.model.Fixtures
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.network.BuildConfig
import com.football.score.app.ads.ui.AdmobBanner
import com.football.score.matches.ui.detail.tabItem.EventScreen
import com.football.score.matches.ui.detail.tabItem.H2HScreen
import com.football.score.matches.ui.detail.tabItem.LineUpScreen
import com.football.score.matches.ui.detail.tabItem.PredictionScreen
import com.football.score.matches.ui.detail.tabItem.StatsScreen
import com.football.score.matches.ui.detail.tabItem.TableScreen
import com.football.ui.DevicePreviews
import com.football.ui.LiveStatus
import com.football.ui.TimerWithFutureTimestamp
import designsystem.component.BackItem
import designsystem.component.DynamicTabRow
import designsystem.component.FootImage
import designsystem.component.FootballTopAppBar
import designsystem.component.MinSpace
import designsystem.component.debounceClick
import kotlinx.coroutines.flow.collectLatest


@OptIn(ExperimentalMaterial3Api::class)
@DevicePreviews
@Composable
fun MatchDetailScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onTeam: (TeamNav) -> Unit,
    onFlagClick: ((TeamNav) -> Unit)? = null,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    viewModel: MatchDetailViewModel = hiltViewModel()
) {

    LaunchedEffect(viewModel.matchDetail) {
        viewModel.loadMatchDetails(viewModel.matchDetail.matchId)
    }
    var adUnit by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.getAdUnit().collectLatest {
            if (it != null) {
                adUnit = it.adUnit.toStringOrEmpty()
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopPolling()
        }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        FixtureDetailScreen(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
            onFlagClick = onFlagClick,
            onBack = onBack,
            onFixtureClick = onFixtureClick,
            onPlayerClick = onPlayerClick,
            onTeam = onTeam
        )
        // AdMob Banner is fixed at the bottom
        if (adUnit.isNotEmpty()) {
            AdmobBanner(
                modifier = Modifier.fillMaxWidth(),
                isDebug = BuildConfig.DEBUG,
                adUnit = adUnit
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FixtureDetailScreen(
    modifier: Modifier = Modifier,
    onFlagClick: ((TeamNav) -> Unit)? = null,
    onBack: (() -> Unit)?,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onTeam: (TeamNav) -> Unit,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()

) {
    val tabs = matchDetailViewModel.tabs.collectAsStateWithLifecycle(arrayListOf())



    Column(
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            FixtureDetailAppBar(onBack, Modifier)
            FixtureHeader(onFlagClick)
        }
        if (tabs.value.size > 1) {
            FixturePage(onPlayerClick, onFixtureClick, onTeam, tabs.value)
        }

    }
}

@Composable
private fun FixturePage(
    onPlayerClick: (PlayerNav) -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onTeam: (TeamNav) -> Unit,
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
    LaunchedEffect(pagerState) {
        // Collect from the a snapshotFlow reading the currentPage
        snapshotFlow { pagerState.currentPage }.collect { page ->
            // Do something with each page change, for example:
            // viewModel.sendPageSelectedEvent(page)
            when (tabs[page]) {
                MatchItem.EVENTS -> matchDetailViewModel.logEvent("Events")
                MatchItem.PREDICTIONS -> matchDetailViewModel.logEvent("Predictions")
                MatchItem.LINEUP -> matchDetailViewModel.logEvent("LineUp")
                MatchItem.TABLE -> matchDetailViewModel.logEvent("Table")
                MatchItem.STATS -> matchDetailViewModel.logEvent("Stats")
                MatchItem.H2H -> matchDetailViewModel.logEvent("H2H")

            }
        }
    }
    Column(Modifier) {
        val items = tabs.map {
            stringResource(
                id = it.res
            )
        }
        DynamicTabRow(tabs = items, selectedIndex = tabIndex) {
            tabIndex = it
        }
        HorizontalPager(
            state = pagerState, modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { index ->
            if (pagerState.currentPage == index) {
                matchDetailViewModel.matchDetail.matchId.apply {

                    when (tabs[index]) {
                        MatchItem.EVENTS -> {

                            EventScreen(fixtureId = this, onPlayerClick = onPlayerClick)
                        }

                        MatchItem.PREDICTIONS -> PredictionScreen(fixtureId = this)
                        MatchItem.LINEUP -> LineUpScreen(
                            fixtureId = this, onPlayerClick = onPlayerClick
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
}


@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun FixtureDetailAppBar(onBack: (() -> Unit)?, modifier: Modifier) {

    FootballTopAppBar(
        navigationIcon = {
            if (onBack != null) {
                BackItem(onBack)
            }
        },
        actions = {
            /*  Row {
                  Icon(
                      imageVector = Icons.Outlined.Star, modifier = Modifier
                          .padding(
                              start = 10.dp, end = 10.dp,
                          )
                          .clickable {

                          }, contentDescription = "", tint = Color.White

                  )
              }*/

        },
        modifier = modifier.testTag("niaTopAppBar"),
    )
}

@Composable
private fun FixtureHeader(
    onFlagClick: ((TeamNav) -> Unit)?,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var fixture by remember {
        mutableStateOf<FixtureDetail.Response?>(null)
    }
    LaunchedEffect(fixture) {
        matchDetailViewModel.matchDetails.collectLatest {
            when (it) {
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
    Column {
        Spacer(modifier = Modifier.size(80.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {

            Column(
                Modifier
                    .weight(0.5f)
                    .align(Alignment.Top)
                    .padding(start = 5.dp)
            ) {
                FootImage(
                    url = matchDetailViewModel.matchDetail.team1Logo.toStringOrEmpty(),
                    contentDescription = "Away",
                    modifier = Modifier
                        .size(60.dp)
                        .align(Alignment.CenterHorizontally)
                        .debounceClick {
                            matchDetailViewModel.matchDetail.apply {
                                onFlagClick?.invoke(
                                    TeamNav(
                                        logo = team1Logo,
                                        name = team1Name,
                                        id = teamId1
                                    )
                                )
                            }
                        })
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = matchDetailViewModel.matchDetail.team1Name.toStringOrEmpty(),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    style = TextStyle(
                        color = Color.White, fontWeight = FontWeight.Bold
                    ), maxLines = 2
                )
            }
            val context= LocalContext.current

            MinSpace()
            Column(
                modifier = Modifier.weight(0.6f)
            ) {

                if (fixture != null) {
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
                                        text = this.fixture?.timestamp?.formatTimeStamp()
                                            .toStringOrEmpty(),
                                        textAlign = TextAlign.Center,
                                        color = Color.White, // Text color
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = context.getLocalizedFixtureStatus(this.fixture?.status?.short.toStringOrEmpty()),
                                        color = Color.White, // Text color
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        } else if (this.goals != null && this.goals?.home != null && this.goals?.away != null) {
                            if (this.fixture?.status?.short.toStringOrEmpty() == "LIVE") {
                                Row(
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LiveStatus(
                                        modifier = Modifier
                                            .size(4.dp)
                                    )
                                    MinSpace()
                                    Text(
                                        text = stringResource(id = R.string.live),
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            MinSpace()
                            Text(
                                text = "${this.goals?.home.toStringOrEmpty()} - ${this.goals?.away.toStringOrEmpty()}",
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.CenterHorizontally),
                                style = TextStyle(fontSize = 32.sp)
                            )
                            MinSpace()
                            if (this.fixture?.status?.short?.canShowElapsedTime() == true && this.fixture?.status?.elapsed!=null){
                                Text(
                                    text = "${this.fixture?.status?.elapsed}'",
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.CenterHorizontally),
                                    style = TextStyle(fontSize = 14.sp)
                                )
                                MinSpace()
                            }
                            Text(
                                text = context.getLocalizedFixtureStatus(this.fixture?.status?.short.toStringOrEmpty()),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                                style = TextStyle(fontWeight = FontWeight.Light),
                                fontSize = 14.sp
                            )
                        } else {
                            Text(
                                text = context.getLocalizedFixtureStatus(this.fixture?.status?.short.toStringOrEmpty()),
                                textAlign = TextAlign.Center,
                                color = Color.White, // Text color
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        MinSpace()
                        VenueDisplay(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            venueName = fixture?.fixture?.venue?.name,
                            city = fixture?.fixture?.venue?.city,
                        )
                    }
                } else {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(20.dp)
                            .align(Alignment.CenterHorizontally),
                        color = Color.White
                    )
                }

            }
            MinSpace()
            Column(
                modifier = (Modifier
                    .weight(0.5f)
                    .align(Alignment.Top)
                    .padding(end = 5.dp))
            ) {
                FootImage(
                    url = matchDetailViewModel.matchDetail.team2Logo.toStringOrEmpty(),
                    contentDescription = "Away",
                    modifier = Modifier
                        .size(60.dp)
                        .align(Alignment.CenterHorizontally)
                        .debounceClick {
                            matchDetailViewModel.matchDetail.apply {
                                onFlagClick?.invoke(
                                    TeamNav(
                                        logo = team2Logo,
                                        name = team2Name,
                                        id = teamId2
                                    )
                                )
                            }
                        })
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = matchDetailViewModel.matchDetail.team2Name.toStringOrEmpty(),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        color = Color.White, fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    ), maxLines = 2
                )
            }


        }
    }
}

@Composable
fun VenueDisplay(venueName: String?, city: String?, modifier: Modifier) {
    Text(
        modifier = modifier,
        text = buildString {
            append(venueName?.takeIf { it.isNotBlank() }?.plus(", ").toStringOrEmpty())
            append(city?.takeIf { it.isNotBlank() } ?: "")
        }.toStringOrHypen(),
        color = Color.White,
        maxLines = 2,
        lineHeight = 12.sp,
        textAlign = TextAlign.Center,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            fontSize = 11.sp, fontWeight = FontWeight.Medium
        )
    )
}

