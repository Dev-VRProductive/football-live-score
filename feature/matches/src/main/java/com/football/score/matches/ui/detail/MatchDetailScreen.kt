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
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.football.common.extensions.formatTimeStamp
import com.football.common.extensions.toStringOrEmpty
import com.football.model.Fixtures
import com.football.ui.DevicePreviews
import com.football.common.R
import com.football.common.extensions.isTimestampToday
import com.football.common.extensions.toIntOrDefault
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.ListItem
import com.football.score.ads.ui.AdmobAdaptiveInline
import com.football.score.matches.ui.detail.tabItem.*
import com.football.ui.Error
import com.football.ui.TimerWithFutureTimestamp
import designsystem.component.NiaBackground

import designsystem.component.NiaScrollableTabRow
import designsystem.icon.NiaIcons
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest


@OptIn(ExperimentalMaterial3Api::class)
@DevicePreviews
@Composable
fun MatchDetailScreen(
    modifier: Modifier = Modifier,
    fixture: String,
    onBack: (() -> Unit)? = null,
    onFlagClick: ((String) -> Unit)? = null,
    onFixtureClick: (String) -> Unit,
    onPlayerClick: (String, String) -> Unit,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var fixtureDetail by remember {
        mutableStateOf<Result<FixtureDetail.Response>>(Result.Loading())
    }
    matchDetailViewModel.loadMatchDetails(fixture)
    LaunchedEffect(Unit) {
        matchDetailViewModel.matchDetails.collectLatest {
            fixtureDetail = it
        }
    }
    NiaBackground {

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when (fixtureDetail) {
                is Result.Error -> {
                    Error()
                }

                is Result.Loading -> {
                    CircularProgressIndicator()
                }

                is Result.Success -> {
                    val response = fixtureDetail as Result.Success

                    FixtureDetailScreen(
                        modifier = Modifier.align(Alignment.TopCenter),
                        fixture = response.data,
                        onFlagClick = onFlagClick,
                        onBack = onBack,
                        onFixtureClick = onFixtureClick,
                        onPlayerClick = onPlayerClick
                    )
                }
            }
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FixtureDetailScreen(
    modifier: Modifier = Modifier,
    fixture: FixtureDetail.Response,
    onFlagClick: ((String) -> Unit)? = null,
    onBack: (() -> Unit)?,
    onFixtureClick: (String) -> Unit,
    onPlayerClick: (String, String) -> Unit,

    ) {

    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(id = R.string.events),
        stringResource(id = R.string.predictions),
        stringResource(id = R.string.lineup),
        stringResource(id = R.string.table),
        stringResource(id = R.string.stats),
        stringResource(id = R.string.h2h)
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


    Column(
        modifier = modifier
    ) {
        FixtureDetailAppBar(onBack, Modifier)
        FixtureHeader(fixture, onFlagClick)
        Column(Modifier) {
            NiaScrollableTabRow(
                modifier = Modifier, selectedTabIndex = tabIndex
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        text = { Text(title) },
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
                    0 -> EventScreen(fixtureId = fixture.fixture?.id.toIntOrDefault())
                    1 -> PredictionScreen(fixtureId = fixture.fixture?.id.toIntOrDefault())
                    2 -> LineUpScreen(
                        fixtureId = fixture.fixture?.id.toIntOrDefault(),
                        onPlayerClick = onPlayerClick
                    )

                    3 -> TableScreen(fixture = fixture)
                    4 -> StatsScreen(fixtureId = fixture.fixture?.id.toIntOrDefault())
                    5 -> H2HScreen(
                        h2h = "${fixture.teams?.home?.id.toStringOrEmpty()}-${fixture.teams?.away?.id.toStringOrEmpty()}",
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
                Icon(
                    imageVector = Icons.Outlined.StarOutline, modifier = Modifier
                        .padding(
                            start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp
                        )
                        .clickable {

                        }, contentDescription = ""
                )

                Icon(
                    imageVector = NiaIcons.MoreVert, modifier = Modifier
                        .padding(
                            start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp
                        )
                        .clickable {

                        }, contentDescription = ""
                )
            }

        },
        modifier = modifier.testTag("niaTopAppBar"),
    )
}

@Composable
private fun FixtureHeader(
    fixture: FixtureDetail.Response, onFlagClick: ((String) -> Unit)?
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .wrapContentHeight()
    ) {

        Column(
            Modifier
                .weight(0.5f)
                .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
        ) {
            AsyncImage(model = fixture.teams?.away?.logo.toStringOrEmpty(),
                contentDescription = "Away",
                modifier = Modifier
                    .size(40.dp)
                    .align(Alignment.CenterHorizontally)
                    .clickable {
                        onFlagClick?.invoke(fixture.teams?.away?.id.toStringOrEmpty())
                    })
            Spacer(modifier = Modifier.size(5.dp))
            Text(
                text = fixture?.teams?.away?.name.toStringOrEmpty(),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                textAlign = TextAlign.Center,
                fontSize = 14.sp,

                )
        }


        Spacer(modifier = Modifier.size(15.dp))
        Column(
            modifier = Modifier.weight(0.5f)
        ) {
            if (fixture.fixture?.status?.short.toStringOrEmpty() == "NS") {
                fixture.fixture?.timestamp?.let {

                    if (it.isTimestampToday()) {
                        TimerWithFutureTimestamp(
                            modifier = Modifier.fillMaxWidth(),
                            it,
                            timeZone = fixture.fixture?.timezone.toStringOrEmpty()
                        )
                    } else {
                        Text(
                            text = fixture.fixture?.timestamp?.formatTimeStamp()
                                .toStringOrEmpty(),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = fixture.fixture?.status?.long.toStringOrEmpty(),
                            color = Color.LightGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                            fontSize = 14.sp
                        )
                    }
                }
            } else if (fixture.goals != null && fixture.goals?.home != null && fixture.goals?.away != null) {
                if (fixture.fixture?.status?.short.toStringOrEmpty()=="LIVE"){
                    Text(
                        text = stringResource(id = R.string.live),
                        color = Color.White,
                        textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.CenterHorizontally))
                    Icon(imageVector = Icons.Filled.Podcasts, contentDescription = "Live", tint = Color.Red , modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                Text(
                    text = "${fixture.goals?.home.toStringOrEmpty()} - ${fixture.goals?.away.toStringOrEmpty()}",
                    color = Color.White, textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.CenterHorizontally),
                    fontSize = 28.sp,
                )
                Spacer(modifier = Modifier.size(20.dp))
                Text(
                    text = fixture.fixture?.status?.long.toStringOrEmpty(),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    fontSize = 14.sp
                )
            } else {
                Text(
                    text = fixture.fixture?.status?.long.toStringOrEmpty(),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

        }
        Spacer(modifier = Modifier.size(15.dp))
        Column(modifier = (Modifier
            .weight(0.5f)
            .padding(end = 5.dp))) {
            AsyncImage(model = fixture.teams?.home?.logo.toStringOrEmpty(),
                contentDescription = "Away",
                modifier = Modifier
                    .size(40.dp)
                    .align(Alignment.CenterHorizontally)
                    .clickable {
                        onFlagClick?.invoke(fixture.teams?.home?.id.toStringOrEmpty())
                    })
            Spacer(modifier = Modifier.size(5.dp))
            Text(
                text = fixture.teams?.home?.name.toStringOrEmpty(),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
            )
        }


    }
}


