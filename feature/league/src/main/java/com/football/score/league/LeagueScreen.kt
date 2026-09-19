package com.football.score.league

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import coil.size.Size
import com.football.common.extensions.DrawColor
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.AdItem
import com.football.model.CountryLeagues
import com.football.model.League
import com.football.model.Leagues
import com.football.model.ListItem
import com.football.score.app.ads.manager.BannerAdManager
import com.football.score.app.ads.ui.AdmobAdaptiveInline
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.FavBtn
import com.football.ui.FavUnFavBtn
import designsystem.F11Card
import designsystem.component.BaseLayout
import designsystem.component.FootImage
import designsystem.component.LeagueChip
import designsystem.component.MinSpace
import designsystem.component.ShimmerLoading
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.component.debounceClick
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


@Composable
internal fun LeagueScreen(
    modifier: Modifier = Modifier,
    onLeagueClick: (League) -> Unit,
    leagueViewModel: LeagueViewModel = hiltViewModel(),
) {
    val followingLeagues by leagueViewModel.followingLeagues.collectAsStateWithLifecycle()
    val favoriteLeagues by leagueViewModel.favoriteLeagues.collectAsStateWithLifecycle()
    var leagueByCountry by remember { mutableStateOf(false) }
    val leaguesResult by leagueViewModel.leagues.collectAsStateWithLifecycle()

    LeagueScreenContent(
        modifier = modifier,
        followingLeagues = followingLeagues,
        favoriteLeagues = favoriteLeagues,
        leagueByCountry = leagueByCountry,
        onLeagueByCountryChange = { leagueByCountry = it },
        leaguesResult = leaguesResult,
        onLeagueClick = onLeagueClick,
        onRetry = { leagueViewModel.fetchLeagues() },
        onToggleFavorite = { league, isFav ->
            if (isFav) {
                leagueViewModel.addLeagueToFollowing(league)
            } else {
                leagueViewModel.removeLeagueFromFollowing(league)
            }
        }
    )
}

@Composable
internal fun LeagueScreenContent(
    modifier: Modifier = Modifier,
    followingLeagues: List<League>,
    favoriteLeagues: Set<String>,
    leagueByCountry: Boolean,
    onLeagueByCountryChange: (Boolean) -> Unit,
    leaguesResult: Result<Pair<List<ListItem>, List<ListItem>>>,
    onLeagueClick: (League) -> Unit,
    onRetry: () -> Unit,
    onToggleFavorite: (League, Boolean) -> Unit
) {
    Column(modifier = modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            MinSpace()
            LeagueChip(
                modifier = Modifier
                    .wrapContentWidth()
                    .wrapContentHeight()
                    .padding(start = 5.dp),
                selected = !leagueByCountry,
                onSelectedChange = {
                    onLeagueByCountryChange(false)
                }) {
                Text(
                    text = stringResource(com.football.common.R.string.league),
                    textAlign = TextAlign.Center
                )
            }
            LeagueChip(
                modifier = Modifier
                    .wrapContentWidth()
                    .wrapContentHeight()
                    .padding(start = 5.dp),
                selected = leagueByCountry,
                onSelectedChange = {
                    onLeagueByCountryChange(true)
                }) {
                Text(
                    text = stringResource(com.football.common.R.string.country),
                    textAlign = TextAlign.Center
                )
            }
        }
        BaseLayout {
            when (leaguesResult) {
                is Result.Error -> {
                    Error(
                        errorType = ErrorType.COMMON,
                        throwable = leaguesResult.exception,
                        onRetry = onRetry
                    )
                }

                is Result.Loading -> {
                    ShimmerLoading(
                        modifier = Modifier
                            .size(Dp.Infinity, 50.dp)
                            .padding(5.dp)
                    )
                }

                is Result.Success -> {
                    val items = leaguesResult.data
                    if (items.first.isEmpty()) {
                        Error(errorType = ErrorType.COMMON)
                    } else {
                        val activeItems = if (leagueByCountry) {
                            items.first
                        } else {
                            items.second
                        }
                        LeaguesItems(
                            leagues = activeItems,
                            onLeagueClick = onLeagueClick,
                            followingLeagues = followingLeagues,
                            favoriteLeagues = favoriteLeagues,
                            onToggleFavorite = onToggleFavorite,
                            leagueViewModel = null // Suppress ViewModel initialization in UI node
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun LeaguesItems(
    modifier: Modifier = Modifier,
    leagues: List<ListItem>,
    onLeagueClick: (League) -> Unit,
    followingLeagues: List<League>,
    favoriteLeagues: Set<String>,
    onToggleFavorite: (League, Boolean) -> Unit,
    leagueViewModel: LeagueViewModel? = null // Made nullable for Previews
) {
    var adUnit by remember { mutableStateOf("") }
    val scrollState = rememberLazyListState() // Track scrolling
    val expandedItemIndex = remember { mutableStateOf<Int?>(null) } // Track expanded item

    val context = LocalContext.current
    LaunchedEffect(leagueViewModel) {
        leagueViewModel?.getLeaguesAdUnit()?.collectLatest {
            if (it != null && it.adUnit.isNotEmpty()) {
                adUnit = it.adUnit.toStringOrEmpty()
                if (BannerAdManager.needsPreload(adUnit)) {
                    BannerAdManager.preloadAd(context, adUnit)
                }
            }
        }
    }

    LazyColumn(
        state = scrollState,
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
    ) {
        item {
            if (followingLeagues.isNotEmpty()) {
                FollowingLeaguesHeader(followingLeagues, onLeagueClick, onToggleFavorite)
            }
        }
        itemsIndexed(leagues, key = { index, item ->
            when (item) {
                is CountryLeagues -> "country_${item.country?.code}_$index"
                is Leagues.Response -> "league_${item.league?.id}_$index"
                is AdItem -> "ad_$index"
                else -> "item_$index"
            }
        }) { index, leagues ->
            when (leagues) {
                is CountryLeagues -> {
                    CountryLeagues(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 8.dp),
                        countryLeagues = leagues,
                        onLeagueClick = onLeagueClick,
                        scrollState = scrollState,
                        index = index,
                        expandedItemIndex = expandedItemIndex,
                        favoriteLeagues = favoriteLeagues,
                        onToggleFavorite = onToggleFavorite
                    )
                }

                is Leagues.Response -> {
                    F11Card(
                        modifier = Modifier.padding(top = 5.dp, bottom = 5.dp)
                    ) {
                        LeagueItem(
                            modifier = Modifier.padding(top = 5.dp, bottom = 5.dp),
                            leagueItem = leagues.league,
                            onLeagueClick = onLeagueClick,
                            isCountryWise = true,
                            favoriteLeagues = favoriteLeagues,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }

                is AdItem -> {
                    if (adUnit.isNotEmpty()) {
                        AdmobAdaptiveInline(adUnit = adUnit)
                    }
                }
            }
        }
    }
}


@Composable
fun FollowingLeaguesHeader(
    leagues: List<League> = arrayListOf(),
    onLeagueClick: (League) -> Unit,
    onToggleFavorite: (League, Boolean) -> Unit
) {
    if (leagues.isNotEmpty()) {
        F11Card(modifier = Modifier.padding(top = 1.dp, bottom = 8.dp)) {
            Column(Modifier.padding(5.dp)) {
                Text(
                    stringResource(com.football.common.R.string.following),
                    modifier = Modifier.padding(5.dp),
                    fontWeight = FontWeight.Bold
                )
                leagues.forEach {
                    FollowingLeagueItem(
                        league = it,
                        onLeagueClick = onLeagueClick,
                        onRemoveFavorite = { league ->
                            // Always remove for following list
                            onToggleFavorite(league, false)
                        }
                    )
                }

            }


        }
    }
}

@Composable
fun CountryLeagues(
    modifier: Modifier = Modifier,
    countryLeagues: CountryLeagues,
    onLeagueClick: (League) -> Unit,
    scrollState: LazyListState,
    index: Int, // Position of the item
    expandedItemIndex: MutableState<Int?>, // Holds the currently expanded item index
    favoriteLeagues: Set<String>,
    onToggleFavorite: (League, Boolean) -> Unit
) {
    val isExpanded = expandedItemIndex.value == index
    val coroutineScope = rememberCoroutineScope()

    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 5.dp, bottom = 5.dp)
            .clickable {
                if (!isExpanded) {
                    expandedItemIndex.value = index // Set the tapped item as expanded

                    coroutineScope.launch {
                        scrollState.animateScrollToItem(index) // Scroll to the tapped item
                    }
                } else {
                    expandedItemIndex.value = null // Collapse if it's already expanded
                }
            }
    ) {
        Column(
            Modifier.fillMaxWidth()
        ) {
            Box(Modifier.padding(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth()
                ) {
                    val painter = rememberAsyncImagePainter(
                        model = ImageRequest.Builder(LocalContext.current)
                            .decoderFactory(SvgDecoder.Factory())
                            .data(countryLeagues.country?.flag.toStringOrEmpty())
                            .error(com.football.common.R.drawable.ic_league_default)
                            .placeholder(com.football.common.R.drawable.ic_league_default)
                            .size(Size.ORIGINAL)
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
                        text = countryLeagues.country?.name.toStringOrEmpty(),
                        style = TextStyle(fontWeight = FontWeight.Bold),
                        fontSize = 18.sp
                    )
                }

                Row(Modifier.align(Alignment.CenterEnd)) {
                    if (!isExpanded) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .defaultMinSize(20.dp)
                                .border(1.dp, shape = CircleShape, color = DrawColor)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .align(Alignment.CenterVertically)
                        ) {
                            Text(
                                text = countryLeagues.response?.size.toStringOrEmpty(),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(start = 5.dp, end = 5.dp)
                            )
                        }
                    }

                    Icon(
                        imageVector = if (isExpanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "Expand",
                        modifier = Modifier
                            .size(35.dp)
                            .padding(4.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp)
            AnimatedVisibility(isExpanded) {
                Column {
                    countryLeagues.response?.forEach { fixtureItem ->
                        LeagueItem(
                            modifier = Modifier
                                .padding(top = 5.dp, end = 5.dp, bottom = 5.dp),
                            leagueItem = fixtureItem?.league,
                            onLeagueClick = onLeagueClick,
                            isCountryWise = true,
                            favoriteLeagues = favoriteLeagues,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun FollowingLeagueItem(
    modifier: Modifier = Modifier,
    league: League,
    onLeagueClick: (League) -> Unit,
    onRemoveFavorite: (League) -> Unit
) {
    league.apply {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .debounceClick {
                    onLeagueClick.invoke(
                        com.football.model.League(
                            name = name,
                            id = id,
                            logo = logo
                        )
                    )

                }) {

            Row(modifier = Modifier.padding(8.dp)) {
                SmallTeamIcon(
                    url = logo.toStringOrEmpty(),
                    contentDescription = "Away",
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .align(Alignment.CenterVertically)
                )
                SmallSpace()
                Text(
                    text = name.toStringOrEmpty(),
                    modifier = Modifier
                        .weight(0.7f)
                        .align(alignment = Alignment.CenterVertically),
                    style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium)
                )
                FavBtn(
                    onClick = {
                        onRemoveFavorite(league)
                    },
                    modifier = Modifier
                        .weight(0.1f)
                        .align(Alignment.CenterVertically),
                )
            }

        }

    }

}

@Composable
fun LeagueItem(
    modifier: Modifier = Modifier,
    leagueItem: League?,
    onLeagueClick: (League) -> Unit,
    isCountryWise: Boolean,
    favoriteLeagues: Set<String>,
    onToggleFavorite: (League, Boolean) -> Unit
) {
    // Ensure `isFollowing` updates reactively when `favoriteLeagues` changes
    val isFollowing = remember(favoriteLeagues, leagueItem?.id) {
        leagueItem?.id?.let { favoriteLeagues.contains(it.toStringOrEmpty()) } == true
    }

    Column(
        modifier = modifier
            .clickable {
                leagueItem?.let { onLeagueClick.invoke(it) }
            }) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(5.dp)
                .fillMaxWidth()
        ) {
            MinSpace()
            FootImage(
                url = leagueItem?.logo.toStringOrEmpty(),
                modifier = Modifier.size(30.dp),
                contentDescription = "League",
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.size(10.dp))
            Text(
                modifier = Modifier.weight(0.8f),
                text = if (isCountryWise) leagueItem?.name.toStringOrEmpty()
                else "${leagueItem?.country.toStringOrEmpty()} - ${leagueItem?.name.toStringOrEmpty()}"
            )

            leagueItem?.let { league ->
                FavUnFavBtn(
                    onFollowClick = { isFav ->
                        onToggleFavorite(league, isFav)
                    },
                    modifier = Modifier.align(Alignment.CenterVertically),
                    isFollowing = isFollowing // Ensure recomposition happens
                )
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

val mockLeague1 = League(
    id = 39,
    name = "Premier League",
    country = "England",
    logo = "https://media.api-sports.io/football/leagues/39.png",
    flag = "https://media.api-sports.io/flags/gb.svg"
)

val mockLeague2 = League(
    id = 140,
    name = "La Liga",
    country = "Spain",
    logo = "https://media.api-sports.io/football/leagues/140.png",
    flag = "https://media.api-sports.io/flags/es.svg"
)

val mockResponseLeagues = listOf(
    Leagues.Response(league = mockLeague1, country = null, seasons = null),
    Leagues.Response(league = mockLeague2, country = null, seasons = null)
)

val mockSuccessResult = Result.Success(
    Pair<List<ListItem>, List<ListItem>>(
        mockResponseLeagues, // Country-wise
        mockResponseLeagues  // Global/League-wise
    )
)

@Preview(name = "Light Mode", showBackground = true)
@Preview(
    name = "Dark Mode",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun LeagueScreenPreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
            LeagueScreenContent(
                followingLeagues = listOf(mockLeague1),
                favoriteLeagues = setOf("39"),
                leagueByCountry = false,
                onLeagueByCountryChange = {},
                leaguesResult = mockSuccessResult,
                onLeagueClick = {},
                onRetry = {},
                onToggleFavorite = { _, _ -> }
            )
        }
    }
}

@Preview(name = "Loading State")
@Composable
fun LeagueScreenLoadingPreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
            LeagueScreenContent(
                followingLeagues = emptyList(),
                favoriteLeagues = emptySet(),
                leagueByCountry = false,
                onLeagueByCountryChange = {},
                leaguesResult = Result.Loading(),
                onLeagueClick = {},
                onRetry = {},
                onToggleFavorite = { _, _ -> }
            )
        }
    }
}

@Preview(name = "Error State")
@Composable
fun LeagueScreenErrorPreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
            LeagueScreenContent(
                followingLeagues = emptyList(),
                favoriteLeagues = emptySet(),
                leagueByCountry = false,
                onLeagueByCountryChange = {},
                leaguesResult = Result.Error(Exception("Network error")),
                onLeagueClick = {},
                onRetry = {},
                onToggleFavorite = { _, _ -> }
            )
        }
    }
}




