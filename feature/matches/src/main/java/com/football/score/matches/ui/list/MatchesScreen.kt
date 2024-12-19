package com.football.score.matches.ui.list

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import coil.size.Size
import com.football.common.extensions.formatTimeStamp
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.ListItem
import com.football.score.ads.ui.AdmobAdaptiveInline
import com.football.ui.Error
import designsystem.component.NiaScrollableTabRow
import com.football.common.R
import com.football.common.extensions.toTimeFormat
import com.football.model.AdItem
import com.football.model.Fixtures
import com.football.model.HideAll
import com.football.model.LeagueResponse
import com.football.ui.ErrorType
import designsystem.component.AppTextField
import designsystem.component.CommonPullToRefresh
import designsystem.component.SmallTeamIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(
    modifier: Modifier = Modifier,
    matchViewModel: MatchViewModel = hiltViewModel(),
    onFixtureClick: (String) -> Unit,
    onLeagueClick: (String) -> Unit,
) {
    var name by remember {
        mutableStateOf("")
    }
    val tabs = matchViewModel.dates
    var tabIndex by remember { mutableIntStateOf(tabs.size.div(2)) }
    val pagerState = rememberPagerState {
        tabs.size
    }
    LaunchedEffect(tabIndex) {
        pagerState.animateScrollToPage(tabIndex)
    }
    Column(modifier = Modifier.fillMaxWidth()) {

        NiaScrollableTabRow(selectedTabIndex = tabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    text = { Text(title.first) },
                    selected = tabIndex == index,
                    onClick = { tabIndex = index },

                    )
            }
        }
        HorizontalPager(
            state = pagerState, modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            beyondViewportPageCount = 0
        ) { index ->
            MatchListing(
                tabs.get(tabIndex).second,
                matchViewModel = matchViewModel,
                onFixtureClick = onFixtureClick,
                onLeagueClick = onLeagueClick
            )
        }

    }
}


@SuppressLint("MutableCollectionMutableState")
@Composable
fun MatchListing(
    date: String,
    matchViewModel: MatchViewModel,
    onFixtureClick: (String) -> Unit,
    onLeagueClick: (String) -> Unit
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var fixtures by remember { mutableStateOf<Result<List<ListItem>>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(date) {
        // Initial fetch
        matchViewModel.getMatches(date).collectLatest {
            fixtures = it
        }
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchViewModel.getMatches(date).collectLatest {
                fixtures = it
                delay(1000)
                isRefreshing = false
            }
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (fixtures) {
            is Result.Error -> {
                Error(errorType = ErrorType.MATCHES)
            }

            is Result.Success -> {
                val schedule = (fixtures as Result.Success).data
                if (schedule.isNotEmpty()) {
                    FixtureItems(
                        fixtures = schedule,
                        onFixtureClick = onFixtureClick, onLeagueClick = onLeagueClick
                    )
                } else {
                    Error(
                        errorType = ErrorType.MATCHES
                    )
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }


}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FixtureItems(
    modifier: Modifier = Modifier,
    fixtures: List<ListItem>,
    onFixtureClick: (String) -> Unit,
    teamId: Int? = -1,
    onLeagueClick: (String) -> Unit
) {
    var hideAll by remember {
        mutableStateOf(false)
    }

    LazyColumn(horizontalAlignment = Alignment.CenterHorizontally) {
        items(fixtures) { fixture ->
            when (fixture) {
                is AdItem -> {
                    AdmobAdaptiveInline()
                }

                is HideAll -> {
                    HideAll(modifier = Modifier, onTap = { hideAll = !hideAll }, isHidden = hideAll)
                }

                is LeagueResponse -> {
                    FixtureItemByLeagues(
                        leagueItem = fixture,
                        onFixtureClick = onFixtureClick,
                        teamId = teamId, onLeagueClick = onLeagueClick,
                        hideAll = hideAll
                    )
                }
            }
        }
    }

}

@Composable
fun HideAll(modifier: Modifier = Modifier, onTap: () -> Unit, isHidden: Boolean) {
    Card(
        modifier = modifier
            .wrapContentWidth()

            .padding(10.dp)
            .clickable {
                onTap.invoke()
            }
    ) {

        if (isHidden) {
            Text(text = stringResource(id = R.string.expand_all), modifier = Modifier.padding(5.dp))

        } else {
            Text(text = stringResource(id = R.string.hide_all), modifier = Modifier.padding(5.dp))

        }
    }
}

@Composable
fun FixtureItemByLeagues(
    modifier: Modifier = Modifier,
    leagueItem: LeagueResponse,
    onFixtureClick: (String) -> Unit,
    onLeagueClick: (String) -> Unit,
    teamId: Int? = -1,
    hideAll: Boolean = false
) {
    var canShowFixtures by remember {
        mutableStateOf(true)
    }
    canShowFixtures = !hideAll
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column {
            Box {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth()
                        .clickable {
                            onLeagueClick.invoke(leagueItem.league?.id.toStringOrEmpty())
                        }
                ) {
                    Log.e("FixtureItemByLeagues: ", leagueItem.league?.flag.toStringOrEmpty())
                    val painter = rememberAsyncImagePainter(
                        model = ImageRequest.Builder(LocalContext.current)
                            .decoderFactory(SvgDecoder.Factory())
                            .data(leagueItem.league?.flag.toStringOrEmpty())
                            .size(Size.ORIGINAL) // Set the target size to load the image at.
                            .build()
                    )
                    Image(
                        painter = painter,
                        contentDescription = "Flag",
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = leagueItem.league?.country.toStringOrEmpty(),
                        style = TextStyle(fontWeight = FontWeight.Bold),
                        fontSize = 18.sp

                    )

                    Spacer(modifier = Modifier.size(4.dp))
                    Text(text = "-", fontSize = 18.sp, modifier = Modifier.padding(4.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = leagueItem.league?.name.toStringOrEmpty(),
                        fontSize = 18.sp,
                        style = TextStyle(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Start
                    )

                }
                Row(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .clickable {
                            canShowFixtures = !canShowFixtures
                        }
                ) {

                    if (!canShowFixtures) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(20.dp) // Set the size of the circle
                                .clip(CircleShape) // Clip the box into a circular shape
                                .background(Color.Gray)
                                .align(Alignment.CenterVertically)// Set the background color
                        ) {
                            Text(
                                text = leagueItem.leagueFixtures?.size.toStringOrEmpty(),
                                color = Color.White, // Text color
                                style = MaterialTheme.typography.titleSmall // Text style
                            )
                        }
                    }

                    Image(
                        imageVector = if (canShowFixtures) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                        colorFilter = ColorFilter.tint(Color.White),
                        contentDescription = "League",
                        modifier = Modifier
                            .size(35.dp)
                            .padding(4.dp)

                    )
                }
            }
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )
            if (canShowFixtures) {
                leagueItem.leagueFixtures?.forEach { fixtureItem ->
                    fixtureItem.apply {
                        Column(
                            modifier = Modifier
                                .padding(3.dp)
                                .fillMaxWidth()
                                .clickable {
                                    onFixtureClick.invoke(fixtureItem.fixture?.id.toStringOrEmpty())
                                }
                        ) {

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
                                    .align(Alignment.CenterHorizontally),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                if (teamId == -1) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(0.4f)
                                    ) {


                                        Row(
                                            Modifier
                                                .align(Alignment.CenterEnd)
                                        ) {
                                            Text(
                                                text = fixture?.status?.short.toStringOrEmpty(),
                                                modifier = Modifier
                                                    .weight(0.1f)
                                                    .clip(
                                                        CircleShape
                                                    )
                                                    .background(Color.Gray)
                                                    .align(Alignment.CenterVertically),
                                                fontSize = 8.sp,
                                                textAlign = TextAlign.Center,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.size(3.dp))
                                            Text(
                                                text = teams?.away?.name.toStringOrEmpty(),
                                                modifier = Modifier.weight(0.5f),
                                                fontSize = 16.sp,
                                                textAlign = TextAlign.End,

                                                )
                                            Spacer(modifier = Modifier.size(2.dp))
                                            SmallTeamIcon(
                                                url = teams?.away?.logo.toStringOrEmpty(),
                                                contentDescription = "Away",
                                                modifier = Modifier.size(25.dp)
                                                    .align(Alignment.CenterVertically),
                                            )

                                        }
                                    }
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .weight(0.2f),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (goals != null && goals?.home != null && goals?.away != null) {
                                            val color = if (teamId != -1) {
                                                Color.Green
                                            } else {
                                                Color.Transparent
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .background(color, RoundedCornerShape(10.dp))
                                                    .padding(
                                                        start = 6.dp,
                                                        end = 6.dp,
                                                        top = 1.dp,
                                                        bottom = 1.dp
                                                    )
                                                    .align(Alignment.CenterVertically)
                                            ) {
                                                Text(
                                                    text = "${goals?.home.toStringOrEmpty()} - ${goals?.away.toStringOrEmpty()}",
                                                    textAlign = TextAlign.Center, fontSize = 14.sp
                                                )
                                            }
                                        } else {

                                            Box {
                                                if (fixture?.status?.short == "PST") {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(1.dp).align(Alignment.Center)
                                                            .drawBehind {
                                                                val yPosition =
                                                                    size.height / 2 // Center of the text
                                                                drawLine(
                                                                    color = Color.Black,
                                                                    start = androidx.compose.ui.geometry.Offset(
                                                                        0f,
                                                                        yPosition
                                                                    ),
                                                                    end = androidx.compose.ui.geometry.Offset(
                                                                        size.width,
                                                                        yPosition
                                                                    ),
                                                                    strokeWidth = 1f
                                                                )
                                                            }
                                                    ){

                                                    }
                                                }
                                                Text(
                                                    text = fixture?.date?.toTimeFormat()
                                                        .toStringOrEmpty(), modifier = Modifier.align(Alignment.Center),
                                                    textAlign = TextAlign.Center, fontSize = 14.sp
                                                )

                                            }
                                        }
                                    }
                                    Box(modifier = Modifier.weight(0.4f)) {
                                        Row(
                                            Modifier.align(Alignment.CenterStart),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            SmallTeamIcon(
                                                modifier = Modifier.size(25.dp),
                                                url = teams?.home?.logo.toStringOrEmpty(),
                                                contentDescription = "Home"
                                            )
                                            Spacer(modifier = Modifier.size(2.dp))
                                            Text(
                                                text = teams?.home?.name.toStringOrEmpty(),
                                                fontSize = 14.sp,
                                                textAlign = TextAlign.Start
                                            )
                                            Spacer(modifier = Modifier.size(2.dp))

                                        }
                                    }


                                } else {
                                    val isTeamHome = teams?.home?.id == teamId
                                    val opponent = if (isTeamHome) {
                                        teams?.away
                                    } else {
                                        teams?.home

                                    }
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .weight(0.4f)
                                    ) {
                                        Text(
                                            text = opponent?.name.toStringOrEmpty(),
                                            fontSize = 14.sp
                                        )
                                        Spacer(modifier = Modifier.size(5.dp))
                                        AsyncImage(
                                            model = opponent?.logo.toStringOrEmpty(),
                                            contentDescription = "Away",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .weight(0.3f),
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        if (fixture?.status?.short.toStringOrEmpty() == "NS") {
                                            Text(
                                                text = fixture?.timestamp?.formatTimeStamp()
                                                    .toStringOrEmpty(),
                                                textAlign = TextAlign.Center, fontSize = 14.sp
                                            )

                                        } else if (goals != null && goals?.home != null && goals?.away != null) {
                                            val color = if (teamId != -1) {
                                                if (goals?.away == goals?.home) {
                                                    MaterialTheme.colorScheme.onSurface
                                                } else if ((teamId == teams?.away?.id && (goals?.away
                                                        ?: 0) > (goals?.home
                                                        ?: 0)) || teamId == teams?.home?.id && (goals?.home
                                                        ?: 0) > (goals?.away ?: 0)
                                                ) {
                                                    Color.Green
                                                } else {
                                                    Color.Red
                                                }
                                            } else {
                                                Color.Transparent
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .background(color, RoundedCornerShape(10.dp))
                                                    .padding(
                                                        start = 6.dp,
                                                        end = 6.dp,
                                                        top = 1.dp,
                                                        bottom = 1.dp
                                                    )
                                            ) {
                                                Text(
                                                    text = "${goals?.home.toStringOrEmpty()} - ${goals?.away.toStringOrEmpty()}",
                                                    color = Color.White,
                                                    textAlign = TextAlign.Center, fontSize = 14.sp
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = fixture?.status?.long.toStringOrEmpty(),
                                                textAlign = TextAlign.Center, fontSize = 14.sp,
                                                style = TextStyle(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                    Row(
                                        Modifier.weight(0.3f),
                                        horizontalArrangement = Arrangement.End
                                    ) {

                                        Text(
                                            text = teams?.home?.name.toStringOrEmpty(),
                                            fontSize = 14.sp
                                        )
                                        Spacer(modifier = Modifier.size(5.dp))
                                        AsyncImage(
                                            model = teams?.home?.logo.toStringOrEmpty(),
                                            contentDescription = "Home",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }


                        }
                    }

                }
            }

        }
    }
}