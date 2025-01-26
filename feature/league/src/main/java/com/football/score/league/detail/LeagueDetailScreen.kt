package com.football.score.league.detail

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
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
import com.football.model.Team
import com.football.model.navigation.PlayerNav
import com.football.network.BuildConfig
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
import com.football.ui.FavButton
import com.football.ui.UnFavButton
import com.football.ui.getDominantColor
import designsystem.component.BackItem
import designsystem.component.FootballTopAppBar
import designsystem.component.NiaScrollableTabRow
import designsystem.component.NiaTab
import designsystem.component.SmallSpace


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
    var teamColor = viewModel.tabColor.collectAsStateWithLifecycle(0xFF4CAF50)

    val selectedYear = viewModel.selectedYear.collectAsStateWithLifecycle(null)
    val seasons = viewModel.seasons.collectAsStateWithLifecycle(null)
    viewModel.checkTeamFollowing(if (BuildConfig.FLAVOR == "demo") "39" else viewModel.leagueId.toStringOrEmpty())
    val isFollowing by viewModel.isLeagueFollowing.collectAsStateWithLifecycle(initialValue = false)
    val leagueItem = viewModel.leagueItem.collectAsStateWithLifecycle(initialValue = null)

    LaunchedEffect(viewModel.leagueId) {
        viewModel.leagueId.toInt().let {
            viewModel.getLeagueById(it)
        }
    }

    Column {
        FootballTopAppBar(
            color = Color(teamColor.value),
            title = {
                if (selectedYear.value != null) {
                    Box(Modifier.padding(start = 8.dp)) {
                        Row(modifier = Modifier.clickable {
                            leagueExpand = !leagueExpand
                        }) {
                            Text(
                                selectedYear.value.toStringOrEmpty(), modifier = Modifier.align(
                                    Alignment.CenterVertically
                                ), color = Color.White, fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Image(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                colorFilter = ColorFilter.tint(Color.White),
                                contentDescription = "KeyboardArrowDown",
                                modifier = Modifier
                                    .size(10.dp)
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
                                },
                                    modifier = Modifier.background(MaterialTheme.colorScheme.onPrimary),
                                )
                            }
                        }
                    }
                }
            },
            navigationIcon = {
                if (onBack != null) {
                    BackItem(onBack)
                }
            },
            actions = {
                Row {
                    SmallSpace()
                    leagueItem.value?.league?.apply {
                        if (!isFollowing) {
                            UnFavButton(onFollowClick = {
                                viewModel.logFavoriteAction()
                                viewModel.addLeagueToFollowing(this)
                            }, modifier = Modifier.align(Alignment.CenterVertically))
                        } else {
                            FavButton(onFollowClick = {
                                viewModel.removeLeagueToFollowing(this)
                            }, modifier = Modifier.align(Alignment.CenterVertically))
                        }
                    }
                    SmallSpace()
                }
            },
            modifier = modifier.testTag("niaTopAppBar"),
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LeagueHeader(
                onFixtureClick = onFixtureClick,
                onPlayerClick = onPlayerClick,
                onTeamClick = onTeamClick,
                dominantColor = teamColor.value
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
    dominantColor: Long,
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
                .background(Color(dominantColor))
                .padding(start = 20.dp)
                .wrapContentHeight()
        ) {

            val painter = rememberAsyncImagePainter(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(leagueDetailViewModel.logo.toStringOrEmpty())
                    .allowHardware(false)
                    .size(coil.size.Size.ORIGINAL) // Set the target size to load the image at.
                    .build()
            )
            var bitmap: Bitmap? = null

            when (val state = painter.state) {
                is AsyncImagePainter.State.Success -> {
                    Log.e("TeamHeader: ", state.result.drawable.intrinsicHeight.toStringOrEmpty())
                    if (state.result.drawable is BitmapDrawable) {
                        bitmap = (state.result.drawable as BitmapDrawable).bitmap
                        getDominantColor(bitmap) {
                            leagueDetailViewModel.updateTabColor(it)
                        }
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Away",
                            modifier = Modifier
                                .size(60.dp)
                                .align(Alignment.CenterVertically)
                        )
                    }
                }

                is AsyncImagePainter.State.Error -> {
                    Log.e("TeamHeader: ", state.result.throwable.localizedMessage)
                }

                else -> {
                    // Handle other states (e.g., loading, error)
                    Log.e("TeamHeader: ", state.toStringOrEmpty())

                }
            }
            Spacer(modifier = Modifier.size(15.dp))
            Column(modifier = (Modifier.weight(0.5f))) {
                Text(
                    text = leagueDetailViewModel.name.toStringOrEmpty(),
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp,
                    color = Color.White
                )

            }
            Spacer(modifier = Modifier.size(5.dp))
            if (leagueItem.value != null) {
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

        if (leagueItem.value != null) {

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
                    NiaScrollableTabRow(
                        containerColor = Color(dominantColor),
                        selectedTabIndex = tabIndex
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
                        if (pagerState.currentPage == index) {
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

                                LeagueSeasonItem.PLAYERS_STATS -> {
                                    LeaguePlayerStatsScreen()
                                }

                                LeagueSeasonItem.TOP_SCORERS -> TopScoresScreen()

                                LeagueSeasonItem.TOP_ASSISTS -> TopAssistsScreen()

                                LeagueSeasonItem.TOP_YELLOW_CARDS -> TopYellowScreen()

                                LeagueSeasonItem.TOP_RED_CARDS -> TopRedCardScreen()

                                LeagueSeasonItem.INJURIES -> InjuriesScreen(
                                    onPlayerClick = onPlayerClick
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

