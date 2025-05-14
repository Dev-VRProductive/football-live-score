package com.football.score.matches.ui.list

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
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
import com.football.common.extensions.getLocalizedFixtureStatus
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
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.DynamicTabRow
import designsystem.component.LiveChip
import designsystem.component.MinSpace
import designsystem.component.NotificationPermissionRequest
import designsystem.component.ShimmerLoading
import designsystem.component.SmallTeamIcon
import designsystem.component.debounceClick
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(
    modifier: Modifier = Modifier,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    matchDate: String? = null,
    currentMatchDate: (String) -> Unit,
    matchViewModel: MatchViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var tabs by remember { mutableStateOf(Utils.generateDateSequenceAsLong(context)) }
    var tabIndex by remember { mutableIntStateOf(tabs.size / 2) }

    // ✅ Correct PagerState setup
    val pagerState = rememberPagerState(
        initialPage = tabIndex,
        pageCount = { tabs.size }
    )
    var showPermissionRequest by remember { mutableStateOf(false) }

    // Delay the permission request by 1 second
    LaunchedEffect(Unit) {
        delay(1000) // 1 second delay
        showPermissionRequest = true
    }
    if (showPermissionRequest) {
        NotificationPermissionRequest {
            matchViewModel.logEventForEnableNotifications()
            Timber.d("Permission Notification permission granted!")
        }
    }
    // ✅ Sync `tabIndex` with `pagerState.currentPage`
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            tabIndex = page
            matchViewModel.logScreenEvent(tabs[page].second)
            currentMatchDate.invoke(tabs[page].second)
        }
    }
    LaunchedEffect(matchDate) {
        if (matchDate?.isNotEmpty() == true) {
            tabs = Utils.generateDateSequenceAsLong(context, matchDate)
            tabIndex = tabs.size / 2
        }
    }

    // ✅ Sync `pagerState` with `tabIndex`
    LaunchedEffect(tabIndex) {
        pagerState.scrollToPage(tabIndex)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        val items = tabs.map { it.first }

        // ✅ Tab Click updates Pager
        DynamicTabRow(tabs = items, selectedIndex = tabIndex) { index ->
            tabIndex = index
        }

        // ✅ Pager Scroll updates Tab
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            beyondViewportPageCount = 1
        ) { index ->
            key(tabs[index].second) {
                val isToday = Utils.isTodayDate(tabs[index].second)
                if (isToday) {
                    TodayMatchListing(
                        date = tabs[index],
                        onFixtureClick = onFixtureClick,
                        onLeagueClick = onLeagueClick,
                        matchViewModel = matchViewModel
                    )
                } else {
                    MatchListing(
                        date = tabs[index],
                        onFixtureClick = onFixtureClick,
                        onLeagueClick = onLeagueClick,
                        matchViewModel = matchViewModel
                    )
                }
            }
        }
    }
}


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

    // ✅ Trigger recomposition when `date.second` changes
    LaunchedEffect(date.second) {
        matchViewModel.getMatches(date.second, false).collectLatest { result ->
            fixtures = result
        }
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchViewModel.getMatchesWithPullToRefresh(date.second, false).collectLatest { result ->
                fixtures = result
                delay(200)
                isRefreshing = false
            }
        }
    }

    CommonPullToRefresh(isRefreshing, onRefresh) {
        when (fixtures) {
            is Result.Error -> MatchError(
                false,
                exception = (fixtures as Result.Error).exception,
                onRetry = onRefresh
            )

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
                    MatchError(liveMatch = false, onRetry = onRefresh)
                }
            }

            is Result.Loading -> {
                ShimmerLoading(
                    modifier = Modifier
                        .size(Dp.Infinity, 100.dp)
                        .padding(5.dp)
                )
            }
        }

    }


}

@Composable
fun TodayMatchListing(
    date: Pair<String, String>,
    matchViewModel: MatchViewModel = hiltViewModel(),
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var fixtures by remember { mutableStateOf<Result<List<ListItem>>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val liveMatch by matchViewModel.live.collectAsStateWithLifecycle(false)

    // ✅ Trigger recomposition when `date.second` changes
    LaunchedEffect(date.second, liveMatch) {
        matchViewModel.getMatches(date.second, liveMatch).collectLatest { result ->
            fixtures = result
        }
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchViewModel.getMatchesWithPullToRefresh(date.second, liveMatch)
                .collectLatest { result ->
                    fixtures = result
                    delay(200)
                    isRefreshing = false
                }
        }
    }

    CommonPullToRefresh(isRefreshing, onRefresh) {
        when (fixtures) {
            is Result.Error -> MatchError(
                liveMatch,
                exception = (fixtures as Result.Error).exception,
                onRetry = onRefresh
            )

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
                        .padding(5.dp)
                )
            }
        }
        Box(modifier = Modifier.fillMaxSize()) {
            if (date.first == stringResource(R.string.today) || date.first == stringResource(R.string.ongoing)) {
                LiveChip(
                    modifier = Modifier
                        .wrapContentWidth()
                        .heightIn(min = 40.dp)
                        .align(Alignment.BottomEnd)
                        .offset(y = (-20).dp, x = (-30).dp),
                    selected = liveMatch,
                    onSelectedChange = {
                        matchViewModel.toggleLive()
                    }, leadingIcon = {
                        Image(
                            painter = painterResource(R.drawable.ic_live_ball),
                            contentDescription = "Live",
                            modifier = Modifier.size(15.dp)
                        )
                    }, label = {
                        Text(
                            stringResource(R.string.live).uppercase(),
                            style = TextStyle(
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (liveMatch) Color.White else Color.Black,

                            )
                    })
            }
        }
    }


}

@Composable
private fun MatchError(
    liveMatch: Boolean,
    exception: Throwable? = Exception(),
    onRetry: () -> Unit
) {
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
    val isClickable = remember { mutableStateOf(true) } // Shared state for all items


    var adUnit by remember { mutableStateOf("") }
    var key by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {

        matchViewModel.getAdListing().collectLatest {
            if (it != null) {
                adUnit = it.adUnit.toStringOrEmpty()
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
            itemsIndexed(fixtures, key = { index, item ->
                when (item) {
                    is Fixtures.Response -> "fixture_${item.fixture?.id}"
                    is AdItem -> "ad_$index"
                    else -> index
                }
            }) { index, fixture ->
                // your when-block here...
                when (fixture) {
                    is AdItem -> {

                        if (adUnit.isNotEmpty()) {
                            AdmobAdaptiveInline(isDebug = BuildConfig.DEBUG, adUnit = adUnit)
                        }

                    }

                    is HideAll -> {
                        HideAll(
                            modifier = Modifier,
                            onTap = { hideAll = !hideAll },
                            isHidden = hideAll
                        )
                    }

                    is Filter -> {
                        //FilterItem()
                    }

                    is SignIn -> {
                        // SignInItem()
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
                                fixtureType,
                                isClickable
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

/*@OptIn(ExperimentalMaterial3Api::class)
@DevicePreviews
@Composable
fun SignInItem(
    modifier: Modifier = Modifier,
    googleSignInViewModel: GoogleSignInViewModel = hiltViewModel()
) {
    var isBottomSheetVisible by remember { mutableStateOf(false) }
    val uiContext = LocalContext.current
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
                        googleSignInViewModel.signInWithGoogle(
                            context = uiContext,
                            onSuccess = { t, yp ->

                            },
                            onError = {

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
                modifier = Modifier.clickable {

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
}*/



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
    val isClickable = remember { mutableStateOf(true) } // Shared state for all items
    var canShowFixtures by rememberSaveable { mutableStateOf(!hideAll) }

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
                        .debounceClick {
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
                            .size(30.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.size(10.dp))

                    Text(
                        text = buildAnnotatedString {
                            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                append("${leagueItem.league?.country.toStringOrEmpty()} - ${leagueItem.league?.name.toStringOrEmpty()}\n")
                            }
                            val round = leagueItem.league?.round.toStringOrEmpty().trim()
                            if (round.isNotBlank()) {
                                withStyle(style = SpanStyle(fontWeight = FontWeight.Light)) {
                                    append(round)
                                }
                            }
                        },
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth(),
                        lineHeight = 14.sp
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
                        MatchItem(fixtureItem, onFixtureClick, teamId, isClickable = isClickable)
                    }
                }
            }
        }
    }
}

/*@Composable
fun MatchItem(
    fixtureItem: Fixtures.Response,
    onFixtureClick: (Fixtures.Response) -> Unit,
    teamId: String? = null,
    fixtureType: FixtureType = FixtureType.LISTING,
    isClickable: MutableState<Boolean>
) {
    fixtureItem.apply {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .debounceClick(isClickable = isClickable) {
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
}*/
@Composable
fun MatchItem(
    fixtureItem: Fixtures.Response,
    onFixtureClick: (Fixtures.Response) -> Unit,
    teamId: String? = null,
    fixtureType: FixtureType = FixtureType.LISTING,
    isClickable: MutableState<Boolean>
) {
    fixtureItem.apply {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 4.dp)
                .debounceClick(isClickable = isClickable) {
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
                    .padding(start = 2.dp, end = 2.dp, top = 3.dp, bottom = 3.dp)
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

                        Text(
                            text = teams?.home?.name.toStringOrEmpty(),
                            modifier = Modifier.weight(0.6f),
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
                            modifier = Modifier.size(35.dp)
                        )

                    }
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .weight(0.3f),
                    verticalArrangement = Arrangement.spacedBy((-6).dp)
                ) {
                    if (goals != null && goals?.home != null && goals?.away != null) {
                        val color = if (teamId != null) {
                            if (goals?.away == goals?.home) {
                                Timber.tag("ColorCheck")
                                    .d("Match Draw: teamId=$teamId, home=${goals?.home}, away=${goals?.away}")
                                DrawColor
                            } else if (
                                (teamId.toIntOrDefault() == teams?.away?.id && teams?.away?.winner == true) ||
                                (teamId.toIntOrDefault() == teams?.home?.id && teams?.home?.winner == true)

                            ) {
                                Timber.tag("ColorCheck")
                                    .d("Win for teamId=$teamId: home=${goals?.home}, away=${goals?.away}, teams=${teams}")
                                GreenColor
                            } else {
                                Timber.tag("ColorCheck")
                                    .d("Loss for teamId=$teamId: home=${goals?.home}, away=${goals?.away}, teams=${teams}")
                                RedColor
                            }
                        } else {
                            Timber.tag("ColorCheck")
                                .d("teamId is null, setting color to Transparent")
                            Color.Transparent
                        }


                        Box(
                            modifier = Modifier
                                .background(color, RoundedCornerShape(10.dp))
                                .padding(horizontal = 3.dp)
                                .align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = "${goals?.home.toStringOrEmpty()} - ${goals?.away.toStringOrEmpty()}",
                                textAlign = TextAlign.Center,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (teamId != null) Color.White else MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {

                        Text(
                            text = fixture?.date?.toTimeFormat().toStringOrEmpty(),
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            textAlign = TextAlign.Center,

                            fontSize = 14.sp,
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
                    val context = LocalContext.current
                    Text(
                        text = context.getLocalizedFixtureStatus(fixture?.status?.short.toStringOrEmpty()),
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.ExtraLight,
                        fontSize = 10.sp,
                    )
                }
                Box(modifier = Modifier.weight(0.4f)) {
                    Row(
                        Modifier.align(Alignment.CenterStart),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SmallTeamIcon(
                            modifier = Modifier.size(35.dp),
                            url = teams?.away?.logo.toStringOrEmpty(),
                            contentDescription = "Home"
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = teams?.away?.name.toStringOrEmpty(),
                            fontSize = 14.sp,
                            modifier = Modifier.weight(0.6f),
                            textAlign = TextAlign.Start,
                            style = if (fixtureType == FixtureType.LISTING) TextStyle(fontWeight = FontWeight.Light) else TextStyle(
                                fontWeight = FontWeight.Medium
                            )

                        )

                    }
                }


            }


        }
    }
}



