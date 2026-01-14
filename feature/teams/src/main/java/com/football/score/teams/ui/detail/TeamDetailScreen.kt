package com.football.score.teams.ui.detail

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.Teams
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.network.BuildConfig
import com.football.score.app.ads.manager.BannerAdManager
import com.football.score.app.ads.ui.AdmobBanner
import com.football.score.teams.ui.detail.tabItem.TeamMatchesScreen
import com.football.score.teams.ui.detail.tabItem.TeamSquadScreen
import com.football.score.teams.ui.detail.tabItem.TeamStatsScreen
import com.football.score.teams.ui.detail.tabItem.TeamTableScreen
import com.football.score.teams.ui.detail.tabItem.TeamTransferScreen
import com.football.ui.FavUnFavBtn
import com.football.ui.getDominantColor
import designsystem.component.BackItem
import designsystem.component.DynamicTabRow
import designsystem.component.FootballTopAppBar
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import designsystem.component.debounceClick
import designsystem.icon.NiaIcons
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamDetailScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onFlagClick: ((String) -> Unit)? = null,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onTeamSearch: (String) -> Unit,
    onTeamClick: (TeamNav) -> Unit,
    viewModel: TeamDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(viewModel.teamDetailInfo.teamId) {
        viewModel.loadTeamLeagues(viewModel.teamDetailInfo.teamId)
        viewModel.checkTeamFollowing(if (BuildConfig.FLAVOR == "demo") "33" else viewModel.teamDetailInfo.teamId)
    }
    var teamColor = viewModel.tabColor.collectAsStateWithLifecycle(0xFF4CAF50)
    val isFollowing by viewModel.isTeamFollowing.collectAsStateWithLifecycle(initialValue = false)

    val teamInfo by viewModel.teamInfo.collectAsStateWithLifecycle(initialValue = Teams.Response())
    var adUnit by remember { mutableStateOf("") }

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.getDetailAdUnit().collectLatest {
            if (it != null && it.adUnit.isNotEmpty()) {
                adUnit = it.adUnit.toStringOrEmpty()
                BannerAdManager.preloadAd(context, adUnit)
            }
        }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier.weight(1f)) {
            FootballTopAppBar(
                title = {
                },
                navigationIcon = {
                    if (onBack != null) {
                        BackItem(onBack)
                    }
                },
                color = Color(teamColor.value),
                actions = {
                    Row {
                        Icon(
                            imageVector = NiaIcons.Search,
                            modifier = Modifier
                                .padding(
                                    start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp
                                )
                                .align(Alignment.CenterVertically)
                                .debounceClick {
                                    onTeamSearch.invoke("Teams")
                                },
                            contentDescription = "", tint = Color.White
                        )

                        MinSpace()
                        teamInfo?.team?.apply {
                            FavUnFavBtn(
                                onFollowClick = {
                                    if (it) {
                                        viewModel.logFavoriteAction()
                                        viewModel.addTeamToFollowing(this)
                                    } else {
                                        viewModel.removeTeamToFollowing(this)

                                    }
                                }, modifier = Modifier.align(Alignment.CenterVertically),
                                isFollowing = isFollowing
                            )
                        }
                        SmallSpace()
                    }

                },
                modifier = modifier.testTag("niaTopAppBar"),
            )
            TeamHeader(
                onFixtureClick = onFixtureClick,
                onPlayerClick = onPlayerClick,
                onLeagueClick = onLeagueClick,
                onTeamClick = onTeamClick,
                dominantColor = teamColor.value
            )
        }
        if (adUnit.isNotEmpty()) {
            AdmobBanner(isDebug = BuildConfig.DEBUG, adUnit = adUnit)
        }

    }
}

@Composable
fun TeamHeader(
    modifier: Modifier = Modifier,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onTeamClick: (TeamNav) -> Unit,
    onLeagueClick: (League) -> Unit,
    dominantColor: Long,
    viewModel: TeamDetailViewModel = hiltViewModel()
) {
    val teamInfo = viewModel.teamInfo.collectAsStateWithLifecycle(initialValue = null)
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
                    .data(viewModel.teamDetailInfo.logo)
                    .allowHardware(false)
                    .size(coil.size.Size.ORIGINAL) // Set the target size to load the image at.
                    .build()
            )
            var bitmap: Bitmap? = null

            when (val state = painter.state) {
                is AsyncImagePainter.State.Success -> {
                    if (state.result.drawable is BitmapDrawable) {
                        bitmap = (state.result.drawable as BitmapDrawable).bitmap
                        getDominantColor(bitmap) {
                            viewModel.updateTabColor(it)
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
                }

                else -> {
                    // Handle other states (e.g., loading, error)

                }
            }

            Spacer(modifier = Modifier.size(15.dp))
            Column(modifier = (Modifier.weight(0.5f))) {
                Text(
                    text = viewModel.teamDetailInfo.teamName,
                    textAlign = TextAlign.Center,
                    fontSize = 20.sp,
                    style = TextStyle(color = Color.White, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.size(5.dp))

                Text(
                    text = teamInfo.value?.team?.country.toStringOrEmpty(),
                    textAlign = TextAlign.Center,
                    color = Color.White,
                    style = TextStyle(fontWeight = FontWeight.Light)
                )

            }


        }

        var tabIndex by remember { mutableIntStateOf(0) }
        val tabs = listOf(
            //  stringResource(id = R.string.overview),
            stringResource(id = R.string.matches),
            stringResource(id = R.string.table),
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
            DynamicTabRow(
                containerColor = Color(dominantColor),
                tabs = tabs, selectedIndex = tabIndex
            ) {
                tabIndex = it
            }
            HorizontalPager(
                state = pagerState, modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                beyondViewportPageCount = 0
            ) { index ->
                if (pagerState.currentPage == index) {
                    when (index) {
                        0 -> TeamMatchesScreen(onFixtureClick = onFixtureClick)
                        1 -> TeamTableScreen(onTeamClick = onTeamClick)
                        2 -> TeamStatsScreen()
                        3 -> TeamTransferScreen(onPlayerClick = onPlayerClick)
                        4 -> TeamSquadScreen(onPlayerClick = onPlayerClick)
                    }
                }
            }

        }
    }
}


@Composable
fun getBitmapFromAsyncImage(imageUrl: String): Bitmap? {
    val painter = rememberAsyncImagePainter(model = imageUrl)
    var bitmap: Bitmap? = null

    when (val state = painter.state) {
        is AsyncImagePainter.State.Success -> {
            bitmap = (state.result.drawable as android.graphics.drawable.BitmapDrawable).bitmap
        }

        else -> {
            // Handle other states (e.g., loading, error)
        }
    }

    return bitmap
}
