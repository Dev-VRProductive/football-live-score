package com.football.score.league.detail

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.football.common.extensions.toStringOrEmpty
import com.football.data.util.LeagueSeasonItem
import com.football.model.Fixtures
import com.football.model.Team
import com.football.model.navigation.LeagueNav
import com.football.model.navigation.PlayerNav
import com.football.network.BuildConfig
import com.football.score.league.detail.tabItem.InjuriesScreen
import com.football.score.league.detail.tabItem.LeagueMatchesScreen
import com.football.score.league.detail.tabItem.LeaguePlayersScreen
import com.football.score.league.detail.tabItem.LeagueTableScreen
import com.football.score.league.detail.tabItem.OddsScreen
import com.football.score.league.detail.tabItem.TopAssistsScreen
import com.football.score.league.detail.tabItem.TopRedCardScreen
import com.football.score.league.detail.tabItem.TopScoresScreen
import com.football.score.league.detail.tabItem.TopYellowScreen
import com.football.ui.FavUnFavBtn
import designsystem.component.FootballTopAppBar
import designsystem.component.NiaScrollableTabRow
import designsystem.component.NiaTab
import designsystem.component.SmallSpace
import designsystem.icon.NiaIcons


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeagueDetailScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onPlayerClick: ((PlayerNav) -> Unit),
    onFixtureClick: (Fixtures.Response) -> Unit,
    onTeamClick: (Team) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {
    var leagueExpand by remember { mutableStateOf(false) }
    val selectedYear = viewModel.selectedYear.collectAsStateWithLifecycle(null)
    val seasons = viewModel.seasons.collectAsStateWithLifecycle(null)
    viewModel.checkTeamFollowing(if (BuildConfig.FLAVOR == "demo") "39" else viewModel.leagueId.toStringOrEmpty())
    val isFollowing by viewModel.isTeamFollowing.collectAsStateWithLifecycle(initialValue = false)
    val leagueItem = viewModel.leagueItem.collectAsStateWithLifecycle(initialValue = null)

    LaunchedEffect(viewModel.leagueId) {
        viewModel.leagueId.toInt().let {
            viewModel.getLeagueById(it)
        }
    }

    Column {
        FootballTopAppBar(
            title = {
                if (selectedYear.value!=null){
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
                            seasons.value?.forEach { item ->
                                DropdownMenuItem(onClick = {
                                    leagueExpand = false
                                    viewModel.updateSelectedYear(item)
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
                        if (it) {
                            leagueItem.value?.league?.let { viewModel.removeLeagueToFollowing(it) }
                        } else {
                            leagueItem.value?.league?.let { viewModel.addLeagueToFollowing(it) }
                        }
                    }, isFollowing = isFollowing, modifier = Modifier.align(Alignment.CenterVertically))
                    SmallSpace()
                }
            },
            modifier = modifier.testTag("niaTopAppBar"),
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LeagueHeader(
                onFixtureClick = onFixtureClick,
                onPlayerClick = onPlayerClick,
                onTeamClick = onTeamClick
            )
        }
    }
}

@Composable
fun LeagueHeader(
    modifier: Modifier = Modifier,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onTeamClick: (Team) -> Unit,
    leagueDetailViewModel: LeagueDetailViewModel = hiltViewModel()
) {
    var tabs by remember {
        mutableStateOf(listOf<LeagueSeasonItem>())
    }
    val selectedYear = leagueDetailViewModel.selectedYear.collectAsStateWithLifecycle(null)
    val leagueItem = leagueDetailViewModel.leagueItem.collectAsStateWithLifecycle(null)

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
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(bottom = 10.dp, top = 10.dp, start = 20.dp)
                .wrapContentHeight()
        ) {

                AsyncImage(
                    model = leagueDetailViewModel.logo.toStringOrEmpty(),
                    contentDescription = "Away",
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .align(Alignment.CenterVertically)
                )
                Spacer(modifier = Modifier.size(15.dp))
                Column(modifier = (Modifier.weight(0.5f))) {
                    Text(
                        text = leagueDetailViewModel.name.toStringOrEmpty(),
                        textAlign = TextAlign.Center,
                        fontSize = 22.sp,
                        color = Color.White
                    )

                }
                Spacer(modifier = Modifier.size(5.dp))
                if (leagueItem.value!=null){
                    Text(
                        text = leagueItem.value?.league?.country.toStringOrEmpty(),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(2.dp),
                        style = TextStyle(fontSize = 14.sp, color = Color.White)
                    )

                }
                Spacer(modifier = Modifier.size(5.dp))






        }

        if (leagueItem.value!=null){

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
                            NiaTab(
                                selected = tabIndex == index,
                                onClick = { tabIndex = index },
                                text = stringResource(
                                    id = title.res
                                )
                            )

                        }
                    }
                    LaunchedEffect(pagerState) {
                        // Collect from the a snapshotFlow reading the currentPage
                        snapshotFlow { pagerState.currentPage }.collect { page ->
                            // Do something with each page change, for example:
                            // viewModel.sendPageSelectedEvent(page)
                            when(tabs[page]){
                                LeagueSeasonItem.FIXTURES -> leagueDetailViewModel.logEvent("matches")
                                LeagueSeasonItem.TABLE -> leagueDetailViewModel.logEvent("table")
                                LeagueSeasonItem.PLAYERS -> leagueDetailViewModel.logEvent("players")
                                LeagueSeasonItem.TOP_SCORERS ->  leagueDetailViewModel.logEvent("top-scorers")
                                LeagueSeasonItem.TOP_ASSISTS -> leagueDetailViewModel.logEvent("top-assists")
                                LeagueSeasonItem.INJURIES -> leagueDetailViewModel.logEvent("injuries")
                                LeagueSeasonItem.TOP_YELLOW_CARDS -> leagueDetailViewModel.logEvent("top-yellow-cards")
                                LeagueSeasonItem.TOP_RED_CARDS -> leagueDetailViewModel.logEvent("top-red-cards")
                                LeagueSeasonItem.PREDICTIONS -> leagueDetailViewModel.logEvent("predictions")
                                LeagueSeasonItem.ODDS -> leagueDetailViewModel.logEvent("odds")
                            }
                        }
                    }
                    HorizontalPager(
                        state = pagerState, modifier = Modifier
                            .fillMaxWidth()

                            .weight(1f)
                    ) { index ->
                        if (pagerState.currentPage==index){
                            when (tabs.get(index)) {
                                LeagueSeasonItem.FIXTURES -> {
                                    LeagueMatchesScreen(
                                        onFixtureClick = onFixtureClick
                                    )

                                }

                                LeagueSeasonItem.TABLE -> LeagueTableScreen(
                                    onTeamClick = onTeamClick
                                )

                                LeagueSeasonItem.PLAYERS -> {
                                    LeaguePlayersScreen(
                                        onPlayerClick = onPlayerClick
                                    )
                                }

                                LeagueSeasonItem.TOP_SCORERS -> TopScoresScreen()

                                LeagueSeasonItem.TOP_ASSISTS -> TopAssistsScreen()

                                LeagueSeasonItem.TOP_YELLOW_CARDS -> TopYellowScreen()

                                LeagueSeasonItem.TOP_RED_CARDS -> TopRedCardScreen()

                                LeagueSeasonItem.INJURIES -> InjuriesScreen(
                                    onPlayerClick= onPlayerClick
                                )

                                LeagueSeasonItem.PREDICTIONS -> {}
                                LeagueSeasonItem.ODDS -> OddsScreen()
                            }
                        }
                    }

                }
            }
        }



    }
}

