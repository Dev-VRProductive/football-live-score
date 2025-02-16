package com.football.score.matches.ui.list

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import coil.size.Size
import com.football.common.FixtureType
import com.football.common.R
import com.football.common.Utils
import com.football.common.extensions.DrawColor
import com.football.common.extensions.GreenColor
import com.football.common.extensions.RedColor
import com.football.common.extensions.toDayDateFormatYear
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toTimeFormat
import com.football.common.result.Result
import com.football.model.AdItem
import com.football.model.Filter
import com.football.model.Fixtures
import com.football.model.HideAll
import com.football.model.League
import com.football.model.LeagueResponse
import com.football.model.ListItem
import com.football.model.SignIn
import com.football.network.BuildConfig
import com.football.score.app.ads.ui.AdmobAdaptiveInline
import com.football.ui.DevicePreviews
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.ShortStatus
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.MinSpace
import designsystem.component.NiaChip
import designsystem.component.NiaScrollableTabRow
import designsystem.component.NiaTab
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.component.Space
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(
    modifier: Modifier = Modifier,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    matchViewModel: MatchViewModel = hiltViewModel()
) {
    val tabs = Utils.generateDateSequenceAsLong(LocalContext.current)
    var tabIndex by remember { mutableIntStateOf(tabs.size.div(2).plus(1)) }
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
            matchViewModel.logScreenEvent(tabs[page].second)
        }
    }
    Column(modifier = Modifier.fillMaxSize()) {

        NiaScrollableTabRow(selectedTabIndex = tabIndex) {
            tabs.forEachIndexed { index, title ->
                NiaTab(
                    selected = tabIndex == index,
                    onClick = { tabIndex = index },
                    text = title.first
                )
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) { index ->
            if (pagerState.currentPage == index) {
                MatchListing(
                    tabs[tabIndex],
                    onFixtureClick = onFixtureClick,
                    onLeagueClick = onLeagueClick,
                    matchViewModel = matchViewModel
                )
            }
        }

    }
}


@SuppressLint("MutableCollectionMutableState")
@Composable
fun MatchListing(
    date: Pair<String, String>,
    matchViewModel: MatchViewModel = hiltViewModel(),
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var fixtures by remember { mutableStateOf<Result<List<ListItem>>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val liveMatch by matchViewModel.live.collectAsStateWithLifecycle(false)
    val today= stringResource(R.string.today)
    LaunchedEffect(liveMatch) {

        if (date.first!=today){
            matchViewModel.getMatches(date.second, false).collectLatest { result ->
                fixtures = result
            }
        }else{
            matchViewModel.getMatches(date.second, liveMatch).collectLatest { result ->
                fixtures = result
            }
        }
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            if (date.first!=today){
                matchViewModel.getMatches(date.second, false).collectLatest { result ->
                    fixtures = result
                    delay(1000)
                    isRefreshing = false
                }
            }else{
                matchViewModel.getMatches(date.second, liveMatch).collectLatest { result ->
                    fixtures = result
                    delay(1000)
                    isRefreshing = false
                }
            }
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (fixtures) {
            is Result.Error -> {
                MatchError(liveMatch, exception = (fixtures as Result.Error).exception, onRetry = onRefresh)
            }

            is Result.Success -> {
                val schedule = (fixtures as Result.Success).data
                if (schedule.isNotEmpty()) {
                    FixtureItems(
                        fixtures = schedule,
                        onFixtureClick = onFixtureClick,
                        onLeagueClick = onLeagueClick,
                        fixtureType = FixtureType.LISTING,
                    )

                } else {
                    MatchError(liveMatch = liveMatch, onRetry = onRefresh)
                }
            }

            is Result.Loading -> {
                ShimmerLoading(
                    modifier = Modifier
                        .size(Dp.Infinity, 100.dp)
                        .padding(5.dp) // Adjust size as needed
                )
            }
        }
        Box(modifier = Modifier.fillMaxSize()){
            if (date.first==stringResource(R.string.today)||date.first==stringResource(R.string.ongoing)){
                FloatingActionButton(
                    onClick = {
                        matchViewModel.toggleLive()

                    },
                    containerColor = if (liveMatch) Color(0xFFB5DC88) else Color(0xE1838080),
                    shape = CircleShape,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 20.dp, bottom = 40.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_live_ball),
                            contentDescription = "Live",
                            modifier = Modifier.size(20.dp)
                        )
                        Text(stringResource(R.string.live), color = Color.White)
                    }

                }
            }
        }
    }


}

@Composable
private fun MatchError(liveMatch: Boolean, exception: Throwable?= Exception(), onRetry:()-> Unit) {
    if (liveMatch) {
        Error(errorType = ErrorType.LIVE_MATCHES, throwable = exception, onRetry = onRetry)
    } else {
        Error(errorType = ErrorType.MATCHES, throwable = exception, onRetry = onRetry)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FixtureItems(
    modifier: Modifier = Modifier,
    fixtures: List<ListItem>,
    onFixtureClick: (Fixtures.Response) -> Unit,
    teamId: String? = null,
    onLeagueClick: (League) -> Unit,
    fixtureType: FixtureType,
    matchViewModel: MatchViewModel = hiltViewModel()

) {

    var adUnit by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {

        matchViewModel.getAdListing().collectLatest {
            if (it!=null){
                adUnit= it.adUnit.toStringOrEmpty()
            }
        }
    }
    var hideAll by remember {
        mutableStateOf(false)
    }
    Box(modifier = Modifier.fillMaxSize()) {

        LazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()
        ) {
            items(fixtures) { fixture ->
                when (fixture) {
                    is AdItem -> {
                        AdmobAdaptiveInline(isDebug = BuildConfig.DEBUG, adUnit = adUnit)
                    }

                    is HideAll -> {
                        HideAll(
                            modifier = Modifier,
                            onTap = { hideAll = !hideAll },
                            isHidden = hideAll
                        )
                    }

                    is Filter -> {
                        FilterItem()
                    }

                    is SignIn -> {
                        SignInItem()
                    }

                    is Fixtures.Response -> {
                        F11Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                        ) {
                            MatchItem(
                                fixtureItem = fixture,
                                onFixtureClick = onFixtureClick,
                                teamId = teamId,
                                fixtureType
                            )
                        }
                    }

                    is LeagueResponse -> {
                        FixtureItemByLeagues(
                            leagueItem = fixture,
                            onFixtureClick = onFixtureClick,
                            teamId = teamId,
                            onLeagueClick = onLeagueClick,
                            hideAll = hideAll,
                        )
                    }
                }
            }


        }

    }


}

@OptIn(ExperimentalMaterial3Api::class)
@DevicePreviews
@Composable
fun SignInItem(modifier: Modifier = Modifier,googleSignInViewModel: GoogleSignInViewModel= hiltViewModel()) {
    var isBottomSheetVisible by remember { mutableStateOf(false) }
    val uiContext=  LocalContext.current
    if (isBottomSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = { isBottomSheetVisible = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row {
                    Text(
                        stringResource(id = R.string.we_can_keep_your_settings_safe),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.weight(0.9f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "",
                        modifier = Modifier
                            .weight(0.1f)
                            .clickable {
                                isBottomSheetVisible = false
                            })
                }
                Spacer(modifier = Modifier.height(45.dp))
                Image(
                    painter = painterResource(id = R.drawable.android_neutral_sq_si),
                    contentDescription = "Google signin",
                    modifier = Modifier.clickable {
                        googleSignInViewModel.signInWithGoogle (context =uiContext,onSuccess = {t,yp->

                        }, onError = {

                        })
                    })

                Spacer(modifier = Modifier.height(15.dp))

            }
        }
    }
    F11Card(
        Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            Icon(imageVector = Icons.Filled.PersonAddAlt1, contentDescription = "Add")
            SmallSpace()
            Text(
                text = stringResource(id = R.string.signin),
                style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                modifier= Modifier.clickable{

                }
            )
            SmallSpace()
            Text(
                text = stringResource(id = R.string.keep_your_info_safe),
                style = TextStyle(fontWeight = FontWeight.Light, fontSize = 14.sp)
            )
            SmallSpace()
            Row(Modifier.align(Alignment.End)) {
                Text(text = stringResource(id = R.string.not_now), modifier = Modifier.clickable {

                })
                Space()
                Text(text = stringResource(id = R.string.signin), modifier = Modifier.clickable {
                    isBottomSheetVisible = true
                })
            }
        }
    }
}

@DevicePreviews
@Composable
fun FilterItem(modifier: Modifier = Modifier) {
    val filters = listOf("ALL", "NS", "LIVE", "FT")
    var selectedChip by remember { mutableStateOf("ALL") }

    F11Card(
        Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(Modifier.padding(10.dp)) {
            Text(
                text = stringResource(id = R.string.filter),
                modifier.align(Alignment.CenterVertically)
            )
            Space()
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { chip ->
                    NiaChip(
                        selected = chip == selectedChip,
                        onSelectedChange = { selectedChip = chip },
                        label = { Text(chip) },
                    )
                }
            }
        }
    }
}

@Composable
fun HideAll(modifier: Modifier = Modifier, onTap: () -> Unit, isHidden: Boolean) {
    F11Card(
        modifier = modifier
            .wrapContentWidth()

            .padding(10.dp)
            .clickable {
                onTap.invoke()
            }) {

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
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    teamId: String? = null,
    hideAll: Boolean = false,

    ) {
    var canShowFixtures by remember {
        mutableStateOf(true)
    }
    canShowFixtures = !hideAll
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
    ) {
        Column(Modifier.background(MaterialTheme.colorScheme.onPrimary)) {
            Row {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(8.dp)
                        .weight(.85f)
                        .clickable {
                            leagueItem.league?.let { onLeagueClick.invoke(it) }
                        }) {
                    val painter = rememberAsyncImagePainter(
                        model = ImageRequest.Builder(LocalContext.current)
                            .decoderFactory(SvgDecoder.Factory())
                            .data(leagueItem.league?.flag.toStringOrEmpty())
                            .error(R.drawable.ic_league_default)
                            .placeholder(R.drawable.ic_league_default)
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
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = "${leagueItem.league?.country.toStringOrEmpty()} - ${leagueItem.league?.name.toStringOrEmpty()}",
                        style = TextStyle(fontWeight = FontWeight.Bold),
                        fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                }
                Row(
                    Modifier
                        .align(Alignment.CenterVertically)
                        .weight(0.15f)
                        .clickable {
                            canShowFixtures = !canShowFixtures
                        }) {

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
                    } else {
                        Spacer(Modifier.size(20.dp))
                    }

                    Icon(
                        imageVector = if (canShowFixtures) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "League",
                        modifier = Modifier
                            .size(35.dp)
                            .padding(4.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp)
            AnimatedVisibility(canShowFixtures) {
                Column {
                    leagueItem.leagueFixtures?.forEach { fixtureItem ->
                        MatchItem(fixtureItem, onFixtureClick, teamId)
                    }
                }
            }
        }
    }
}

@Composable
fun MatchItem(
    fixtureItem: Fixtures.Response,
    onFixtureClick: (Fixtures.Response) -> Unit,
    teamId: String? = null,
    fixtureType: FixtureType = FixtureType.LISTING
) {
    fixtureItem.apply {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)

                .clickable {
                    onFixtureClick.invoke(fixtureItem)
                }) {
            when (fixtureType) {
                FixtureType.H2H -> {
                    HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 2.dp)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(2.dp)
                    ) {
                        Text(
                            text = fixture?.date?.toDayDateFormatYear().toStringOrEmpty(),
                            modifier = Modifier.align(alignment = Alignment.CenterStart),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                        )


                        Row(
                            Modifier.align(Alignment.CenterEnd),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SmallTeamIcon(
                                url = league?.logo.toStringOrEmpty(),
                                modifier = Modifier.size(15.dp)
                            )
                            MinSpace()
                            Text(
                                text = league?.name.toStringOrEmpty(),
                                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)

                            )
                        }
                    }

                }

                FixtureType.LISTING -> {
                }

                FixtureType.LEAGUES -> {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        Text(
                            text = fixture?.date?.toDayDateFormatYear().toStringOrEmpty(),
                            modifier = Modifier.align(alignment = Alignment.CenterStart),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                        )
                    }
                    HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 2.dp)
                }

                FixtureType.TEAMS -> {
                    HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 2.dp)

                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        Text(
                            text = fixture?.date?.toDayDateFormatYear().toStringOrEmpty(),
                            modifier = Modifier.align(alignment = Alignment.CenterStart),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                        )

                        Text(
                            text = league?.name.toStringOrEmpty(),
                            modifier = Modifier.align(alignment = Alignment.CenterEnd),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)

                        )
                    }
                }

                FixtureType.PLAYERS -> {
                    HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 2.dp)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        Text(
                            text = fixture?.date?.toDayDateFormatYear().toStringOrEmpty(),
                            modifier = Modifier.align(alignment = Alignment.CenterStart),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                        )

                        Text(
                            text = league?.name.toStringOrEmpty(),
                            modifier = Modifier.align(alignment = Alignment.CenterEnd),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)

                        )
                    }
                }
            }



            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(start = 4.dp, end = 4.dp, top = 3.dp, bottom = 3.dp)
                    .align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.Start
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.4f)
                ) {


                    Row(
                        Modifier.align(Alignment.CenterEnd),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ShortStatus(
                            modifier = Modifier.weight(0.1f),
                            title = fixture?.status?.short.toStringOrEmpty()
                        )

                        Spacer(modifier = Modifier.size(3.dp))
                        Text(
                            text = teams?.home?.name.toStringOrEmpty(),
                            modifier = Modifier.weight(0.5f),
                            fontSize = 14.sp,
                            textAlign = TextAlign.End,
                            style = if (fixtureType == FixtureType.LISTING) TextStyle(fontWeight = FontWeight.Light) else TextStyle(
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        SmallTeamIcon(
                            url = teams?.home?.logo.toStringOrEmpty(),
                            contentDescription = "Away",
                            modifier = Modifier.size(25.dp)
                        )

                    }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .weight(0.15f),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    if (goals != null && goals?.home != null && goals?.away != null) {
                        Log.d(
                            "MatchItem: ",
                            "TeamId $teamId :->Home ${teams?.home?.id} Away ${teams?.away?.id} --> Goals Home ${goals?.home} Away ${goals?.away}"
                        )
                        val color = if (teamId != null) {
                            if (goals?.away == goals?.home) {
                                DrawColor
                            } else if ((teamId.toIntOrDefault() == teams?.away?.id && (goals?.away
                                    ?: 0) > (goals?.home
                                    ?: 0)) || teamId.toIntOrDefault() == teams?.home?.id && (goals?.home
                                    ?: 0) > (goals?.away ?: 0)
                            ) {
                                GreenColor
                            } else {
                                RedColor
                            }
                        } else {
                            Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .background(color, RoundedCornerShape(10.dp))
                                .padding(
                                    start = 4.dp, end = 4.dp, top = 2.dp, bottom = 2.dp
                                )
                                .align(Alignment.CenterVertically)
                        ) {
                            Text(
                                text = "${goals?.home.toStringOrEmpty()} - ${goals?.away.toStringOrEmpty()}",
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp,
                                style = TextStyle(fontWeight = FontWeight.Medium),
                                color = if (teamId != null) Color.White else MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {

                        Box {
                            Text(
                                text = fixture?.date?.toTimeFormat().toStringOrEmpty(),
                                modifier = Modifier.align(Alignment.Center),
                                textAlign = TextAlign.Center,

                                fontSize = 16.sp,
                                style = TextStyle(
                                    fontWeight = FontWeight.Medium,
                                    textDecoration = if (fixture?.status?.short == "PST") {
                                        TextDecoration.LineThrough
                                    } else {
                                        TextDecoration.None
                                    }
                                )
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
                            url = teams?.away?.logo.toStringOrEmpty(),
                            contentDescription = "Home"
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = teams?.away?.name.toStringOrEmpty(),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Start,
                            style = if (fixtureType == FixtureType.LISTING) TextStyle(fontWeight = FontWeight.Light) else TextStyle(
                                fontWeight = FontWeight.Medium
                            )

                        )
                        Spacer(modifier = Modifier.size(2.dp))

                    }
                }


            }


        }
    }
}

@Composable
fun ShimmerLoading(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(
        Color.LightGray.copy(alpha = 0.4f),
        Color.LightGray.copy(alpha = 0.1f),
        Color.LightGray.copy(alpha = 0.4f)
    )
) {
    val transition = rememberInfiniteTransition()
    val translateX by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500)
        )
    )
    LazyColumn {
        items(20) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = colors,
                            startX = translateX,
                            endX = translateX + 500f
                        ), RoundedCornerShape(4.dp)
                    )
            )
            MinSpace()
        }
    }
}

@Composable
fun TeamMatchesLoading(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(
        Color.LightGray.copy(alpha = 0.4f),
        Color.LightGray.copy(alpha = 0.1f),
        Color.LightGray.copy(alpha = 0.4f)
    )
) {
    val transition = rememberInfiniteTransition()
    val translateX by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500)
        )
    )
    Column {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = colors,
                        startX = translateX,
                        endX = translateX + 500f
                    ), RoundedCornerShape(4.dp)
                )
        )
        MinSpace()
    }
}