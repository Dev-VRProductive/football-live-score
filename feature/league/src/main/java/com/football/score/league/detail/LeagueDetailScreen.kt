package com.football.score.league.detail

import android.graphics.drawable.BitmapDrawable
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.football.common.extensions.toStringOrEmpty
import com.football.data.util.LeagueSeasonItem
import com.football.model.Fixtures
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.network.BuildConfig
import com.football.score.app.ads.ui.AdmobBanner
import com.football.score.league.detail.tabItem.InjuriesScreen
import com.football.score.league.detail.tabItem.LeagueMatchesScreen
import com.football.score.league.detail.tabItem.LeaguePlayerStatsScreen
import com.football.score.league.detail.tabItem.LeaguePlayersScreen
import com.football.score.league.detail.tabItem.LeagueTableScreen
import com.football.score.league.detail.tabItem.OddsScreen
import com.football.score.league.detail.tabItem.TopAssistsScreen
import com.football.score.league.detail.tabItem.TopRedCardScreen
import com.football.score.league.detail.tabItem.TopScoresScreen
import com.football.score.league.detail.tabItem.TopYellowScreen
import com.football.ui.FavUnFavBtn
import com.football.ui.getDominantColor
import designsystem.component.BackItem
import designsystem.component.DynamicTabRow
import designsystem.component.FootballTopAppBar
import designsystem.component.ShimmerLoading
import designsystem.component.SmallSpace
import kotlinx.coroutines.flow.collectLatest


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeagueDetailScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onPlayerClick: (PlayerNav) -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onTeamClick: (TeamNav) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {
    val teamColor by viewModel.tabColor.collectAsStateWithLifecycle(0xFF4CAF50)
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle(null)
    val seasons by viewModel.seasons.collectAsStateWithLifecycle(null)
    val isFollowing by viewModel.isLeagueFollowing.collectAsStateWithLifecycle(initialValue = false)
    val leagueItem by viewModel.leagueItem.collectAsStateWithLifecycle(initialValue = null)
    var adUnit by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.getDetailAdUnit().collectLatest {
            if (it != null) {
                adUnit = it.adUnit.toStringOrEmpty()
            }
        }
    }
    // Fetch league details once when leagueId is set
    LaunchedEffect(viewModel.leagueId) {
        viewModel.leagueId.toIntOrNull()?.let { leagueId ->
            viewModel.getLeagueById(leagueId)
            viewModel.checkTeamFollowing(if (BuildConfig.FLAVOR == "demo") "39" else leagueId.toString())
        }
    }

    Column {
        /*** 🔹 Top App Bar ***/
        FootballTopAppBar(
            color = Color(teamColor),
            title = {
                LeagueYearDropdown(
                    selectedYear,
                    seasons,
                    onYearSelected = viewModel::updateSelectedYear
                )
            },
            navigationIcon = {
                onBack?.let { BackItem(it) }
            },
            actions = {
                leagueItem?.league?.let { league ->
                    Row {
                        SmallSpace()
                        FavUnFavBtn(
                            onFollowClick = {
                                if (it) {
                                    viewModel.logFavoriteAction()
                                    viewModel.addLeagueToFollowing(league)
                                } else {
                                    viewModel.removeLeagueToFollowing(league)
                                }
                            }, modifier = Modifier.align(Alignment.CenterVertically),
                            isFollowing = isFollowing
                        )
                        SmallSpace()
                    }
                }
            },
            modifier = modifier.testTag("niaTopAppBar"),
        )

        /*** 🔹 League Header ***/
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // LeagueHeader fills the remaining space
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LeagueHeader(
                    onFixtureClick = onFixtureClick,
                    onPlayerClick = onPlayerClick,
                    onTeamClick = onTeamClick,
                    dominantColor = teamColor
                )
            }

            // AdMobBanner remains fixed at the bottom if adUnit is available
            if (adUnit.isNotEmpty()) {
                AdmobBanner(
                    modifier = Modifier
                        .fillMaxWidth(),
                    isDebug = BuildConfig.DEBUG,
                    adUnit = adUnit
                )
            }
        }


    }
}

/**
 * 🔹 Separate Composable for Year Dropdown - Cleaner Code & Better Readability
 */
@Composable
fun LeagueYearDropdown(
    selectedYear: Int?,
    seasons: List<Int>?,
    onYearSelected: (Int) -> Unit
) {
    var leagueExpand by remember { mutableStateOf(false) }

    selectedYear?.let {
        Box(Modifier.padding(start = 8.dp)) {
            Row(modifier = Modifier.clickable { leagueExpand = !leagueExpand }) {
                Text(
                    it.toString(),
                    modifier = Modifier.align(Alignment.Top),
                    color = Color.White,
                    fontSize = 16.sp,

                    )
                Spacer(modifier = Modifier.size(4.dp))
                Image(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    colorFilter = ColorFilter.tint(Color.White),
                    contentDescription = "Dropdown Icon",
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                )
            }

            DropdownMenu(
                expanded = leagueExpand,
                onDismissRequest = { leagueExpand = false },
                modifier = Modifier.width(200.dp)
            ) {
                seasons?.forEach { year ->
                    DropdownMenuItem(
                        onClick = {
                            leagueExpand = false
                            onYearSelected(year)
                        },
                        text = { Text(text = year.toString()) },
                        modifier = Modifier.background(MaterialTheme.colorScheme.onPrimary)
                    )
                }
            }
        }
    }
}


@Composable
fun LeagueHeader(
    modifier: Modifier = Modifier,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onTeamClick: (TeamNav) -> Unit,
    dominantColor: Long,
    leagueDetailViewModel: LeagueDetailViewModel = hiltViewModel()
) {
    val tabs = remember { mutableStateListOf<LeagueSeasonItem>() }
    val selectedYear by leagueDetailViewModel.selectedYear.collectAsStateWithLifecycle(null)
    val leagueItem by leagueDetailViewModel.leagueItem.collectAsStateWithLifecycle(null)

    // Update tabs when the selected year changes
    LaunchedEffect(selectedYear) {
        leagueDetailViewModel.getLeagueTabs()?.let {
            tabs.clear()
            tabs.addAll(it)

        }
    }

    Column {
        /*** 🔹 Header Row with Image & League Name ***/
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(dominantColor))
                .padding(start = 20.dp)
                .wrapContentHeight()
        ) {
            val context = LocalContext.current
            val painter = rememberAsyncImagePainter(
                model = ImageRequest.Builder(context)
                    .data(leagueDetailViewModel.logo.toStringOrEmpty())
                    .allowHardware(false)
                    .size(coil.size.Size.ORIGINAL)
                    .build()
            )

            // Extract dominant color efficiently
            val bitmap = (painter.state as? AsyncImagePainter.State.Success)
                ?.result
                ?.drawable
                ?.let { it as? BitmapDrawable }
                ?.bitmap

            bitmap?.let {
                getDominantColor(it) { color ->
                    leagueDetailViewModel.updateTabColor(color)
                }
            }

            Image(
                painter = painter,
                contentDescription = "League Logo",
                modifier = Modifier
                    .size(60.dp)
                    .align(Alignment.CenterVertically)
            )

            Spacer(modifier = Modifier.size(15.dp))

            Column(modifier = Modifier.weight(0.5f)) {
                Text(
                    text = leagueDetailViewModel.name.toStringOrEmpty(),
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp,
                    color = Color.White
                )
                leagueItem?.league?.country?.let { country ->
                    Text(
                        text = country,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(2.dp),
                        style = TextStyle(fontSize = 14.sp, color = Color.White)
                    )
                }
            }
        }

        if (tabs.isNotEmpty() && leagueItem != null) {
            /*** 🔹 Tabs & Content ***/

            leagueItem?.let {
                var tabIndex by remember { mutableIntStateOf(0) }
                val pagerState = rememberPagerState { tabs.size }

                LaunchedEffect(tabIndex) {
                    pagerState.animateScrollToPage(tabIndex)
                }
                tabIndex = tabIndex.coerceAtMost(tabs.lastIndex)
                LaunchedEffect(pagerState.currentPage) {
                    tabIndex = pagerState.currentPage
                }

                if (tabs.isNotEmpty()) {
                    val items = tabs.map { stringResource(it.res) }
                    Column(modifier = Modifier.fillMaxWidth()) {
                        DynamicTabRow(
                            containerColor = Color(dominantColor),
                            tabs = items,
                            selectedIndex = tabIndex
                        ) {
                            tabIndex = it
                        }

                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) { index ->
                            when (tabs[index]) {
                                LeagueSeasonItem.FIXTURES -> LeagueMatchesScreen(onFixtureClick = onFixtureClick)
                                LeagueSeasonItem.TABLE -> LeagueTableScreen(onTeamClick = onTeamClick)
                                LeagueSeasonItem.PLAYERS -> LeaguePlayersScreen(onPlayerClick = onPlayerClick)
                                LeagueSeasonItem.PLAYERS_STATS -> LeaguePlayerStatsScreen(
                                    onPlayerClick = onPlayerClick
                                )

                                LeagueSeasonItem.TOP_SCORERS -> TopScoresScreen()
                                LeagueSeasonItem.TOP_ASSISTS -> TopAssistsScreen()
                                LeagueSeasonItem.TOP_YELLOW_CARDS -> TopYellowScreen()
                                LeagueSeasonItem.TOP_RED_CARDS -> TopRedCardScreen()
                                LeagueSeasonItem.INJURIES -> InjuriesScreen(onPlayerClick = onPlayerClick)
                                LeagueSeasonItem.PREDICTIONS -> {}
                                LeagueSeasonItem.ODDS -> OddsScreen()
                            }
                        }
                    }
                }
            }
        } else {
            ShimmerLoading(
                modifier = Modifier
                    .size(Dp.Infinity, 100.dp)
                    .padding(5.dp) // Adjust size as needed
            )
        }
    }
}


