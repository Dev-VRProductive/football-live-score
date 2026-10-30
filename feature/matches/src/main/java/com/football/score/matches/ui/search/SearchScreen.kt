package com.football.score.matches.ui.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.FixtureType
import com.football.common.R
import com.football.common.Utils
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.Leagues
import com.football.model.ListItem
import com.football.model.Player
import com.football.model.PlayerProfile
import com.football.model.Team
import com.football.model.Teams
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.MatchItem
import com.football.ui.stability.StableMatchUiModel
import com.football.ui.toUiModel
import designsystem.F11Card
import designsystem.component.BaseLayout
import designsystem.component.DatePickerBottomSheet
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.NiaFilterChip
import designsystem.component.ShimmerLoading
import designsystem.icon.NiaIcons
import designsystem.theme.FootballTheme
import kotlinx.coroutines.delay


@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    type: String = "",
    date: String = "",
    onLeagueClick: (League) -> Unit,
    onTeamClick: (TeamNav?) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onBack: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val result by viewModel.items.collectAsStateWithLifecycle(Result.Loading())
    val trendingPlayers by viewModel.trendingPlayers.collectAsStateWithLifecycle()
    val selectedDate = viewModel.selectedDate.collectAsStateWithLifecycle(null)
    var query by remember { mutableStateOf("") }

    // SearchScreen is shown as an in-place overlay (not a nav destination), so there's no
    // NavBackStackEntry to source these from — the overlay's opener passes them directly, and
    // this seeds the ViewModel's own date state once per time the overlay is opened (this whole
    // composable is torn down when the overlay is dismissed, so LaunchedEffect(Unit) re-runs
    // fresh on every reopen).
    LaunchedEffect(Unit) {
        if (date.isNotBlank()) {
            viewModel.updateDate(date)
        }
    }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var isActive by remember { mutableStateOf(true) }
    // SearchScreen is always shown already-expanded (it's a full-screen overlay, not a docked
    // bar that grows into one) — Material3's SearchBar installs its own back handler while
    // expanded and calls this with `false` on system back, which used to just collapse the bar
    // in place, leaving an empty husk floating over a blank screen (the overlay itself stayed
    // open with nothing in it). Since there's no "collapsed" state we ever want to show, a
    // collapse request means the user backed out of search entirely.
    val onExpandedChange: (Boolean) -> Unit = { active ->
        if (active) isActive = true else onBack()
    }
    var showSheet by remember { mutableStateOf(false) }

    var selectedHint by remember { mutableStateOf("") }
    LaunchedEffect(isActive) {
        if (isActive) {
            delay(300) // Give time for UI to settle
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }
    val chipItems = listOf(
        stringResource(id = R.string.teams),
        stringResource(id = R.string.leagues),
        stringResource(id = R.string.players),
        stringResource(id = R.string.matches)
    )

    val chipHint = listOf(
        stringResource(id = R.string.search_teams),
        stringResource(id = R.string.search_leagues),
        stringResource(id = R.string.search_players),
        stringResource(id = R.string.search_matches)
    )

    var selectedChip by remember {
        mutableStateOf(
            viewModel.getType(
                type, chipItems
            )
        )
    }

    LaunchedEffect(selectedChip, query) {
        when (selectedChip) {
            chipItems[0] -> {
                viewModel.searchTeam(query)
                selectedHint = chipHint[0]
            }

            chipItems[1] -> {
                viewModel.searchLeague(query)
                selectedHint = chipHint[1]

            }

            chipItems[2] -> {
                selectedHint = chipHint[2]
                viewModel.searchPlayer(query)

            }

            chipItems[3] -> {
                viewModel.searchInMatch(query)
                selectedHint = chipHint[3]

            }
        }
    }
    LaunchedEffect(selectedDate.value) {
        if (selectedChip.equals(chipItems[3])) {
            viewModel.getMatchForToday(selectedDate.value.toStringOrEmpty())
        }
    }
    BaseLayout {
        SearchBar(
            inputField = {
                SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = { query = it },
                    onSearch = { keyboardController?.hide() },
                    expanded = isActive,
                    onExpandedChange = onExpandedChange,
                    placeholder = { Text(selectedHint) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search, contentDescription = "Search Icon"
                        )
                    },
                    trailingIcon = {
                        Text(
                            text = stringResource(id = R.string.cancel),
                            modifier = Modifier
                                .padding(end = 5.dp)
                                .clickable {
                                    query = ""
                                    keyboardController?.hide()
                                    onBack()
                                })
                    },
                    // A separate SearchBarDefaults.colors() call defaults back to the tinted
                    // container color even though the outer SearchBar below is set to
                    // transparent — the input field paints its own container independently, so
                    // it needs the same override or the cream tint reappears just on this row.
                    colors = SearchBarDefaults.colors(containerColor = Color.Transparent).inputFieldColors
                )
            },
            expanded = isActive,
            onExpandedChange = onExpandedChange,
            // Material3's default expanded-panel container is a tinted surface color (reads as
            // a faint cream/lavender tint against this app's near-white background), not pure
            // white. This panel is always shown inside the overlay's own Surface (see NiaApp.kt),
            // so making it transparent lets that Surface's background show through directly
            // instead of layering a second, mismatched tint on top — correct in both themes.
            colors = SearchBarDefaults.colors(containerColor = Color.Transparent),
            modifier = Modifier
                .focusRequester(focusRequester)
                .focusable(),
            content = {

                Column(Modifier.fillMaxSize()) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(chipItems) { chip ->
                            NiaFilterChip(
                                selected = chip == selectedChip,
                                onSelectedChange = { selectedChip = chip },
                                label = { Text(chip) })
                        }
                    }
                    if (selectedChip == chipItems[3]) {
                        Row(Modifier.align(Alignment.End)) {
                            Row(
                                Modifier
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .padding(5.dp)
                                    .clickable {
                                        showSheet = true
                                    }


                            ) {
                                Icon(
                                    imageVector = NiaIcons.Calender,
                                    modifier = Modifier
                                        .size(15.dp)
                                        .align(Alignment.CenterVertically),
                                    contentDescription = "",
                                    tint = Color.White
                                )
                                MinSpace()
                                Text(
                                    Utils.getReadableMatchDate(
                                        context = context,
                                        selectedDate.value
                                    ), modifier = Modifier,
                                    color = Color.White
                                )
                            }
                            MinSpace()
                        }
                    }
                    when (result) {
                        is Result.Error -> {
                            // An empty query can still land here (e.g. the Matches chip's
                            // default "today"/"yesterday" fetch failing before the user has
                            // typed anything) — showing "No results found for ..." with nothing
                            // after "for" reads as a bug rather than a real empty-search result,
                            // so a blank query gets the neutral idle prompt instead.
                            if (query.isNotBlank()) {
                                Error(
                                    modifier = Modifier.fillMaxSize(),
                                    errorType = ErrorType.NoResult,
                                    message = stringResource(
                                        id = R.string.no_result_found_for, query
                                    )
                                )
                            } else {
                                SearchIdlePrompt(
                                    modifier = Modifier.fillMaxSize(),
                                    trendingPlayers = if (selectedChip == chipItems[2]) trendingPlayers else emptyList(),
                                    onPlayerClick = onPlayerClick
                                )
                            }
                        }

                        is Result.Loading -> {
                            ShimmerLoading(
                                modifier = Modifier
                                    .size(Dp.Infinity, 100.dp)
                                    .padding(5.dp)
                            )
                        }

                        is Result.Success -> {
                            val data = (result as Result.Success<List<ListItem?>>).data
                            if (data.isEmpty() && query.isNotEmpty()) {
                                Error(
                                    modifier = Modifier.fillMaxSize(),
                                    errorType = ErrorType.NoResult,
                                    message = stringResource(
                                        id = R.string.no_result_found_for, query
                                    )
                                )
                            } else if (data.isEmpty() && query.isEmpty()) {
                                SearchIdlePrompt(
                                    modifier = Modifier.fillMaxSize(),
                                    trendingPlayers = if (selectedChip == chipItems[2]) trendingPlayers else emptyList(),
                                    onPlayerClick = onPlayerClick
                                )
                            } else {

                                LazyColumn {
                                    itemsIndexed(data) { index, item ->
                                        when (item) {
                                            is Leagues.Response -> LeagueItem(
                                                item.league,
                                                onLeagueClick = { league ->
                                                    viewModel.logSearchResultClicked(
                                                        query = query,
                                                        resultType = "league",
                                                        resultId = league?.id?.toString() ?: "",
                                                        position = index
                                                    )
                                                    onLeagueClick(league)
                                                }
                                            )

                                            is Teams.Response -> TeamItem(
                                                item.team,
                                                onTeamClick = { team ->
                                                    viewModel.logSearchResultClicked(
                                                        query = query,
                                                        resultType = "team",
                                                        resultId = team?.id?.toString() ?: "",
                                                        position = index
                                                    )
                                                    onTeamClick(team)
                                                }
                                            )

                                            is PlayerProfile.Response -> PlayerItem(
                                                item.player,
                                                onPlayerClick = { playerNav ->
                                                    viewModel.logSearchResultClicked(
                                                        query = query,
                                                        resultType = "player",
                                                        resultId = playerNav.id,
                                                        position = index
                                                    )
                                                    onPlayerClick(playerNav)
                                                }
                                            )

                                            is Fixtures.Response -> MatchItem(
                                                StableMatchUiModel(item.toUiModel()),
                                                onFixtureClick = { fixture ->
                                                    viewModel.logSearchResultClicked(
                                                        query = query,
                                                        resultType = "fixture",
                                                        resultId = fixture.fixture?.id?.toString() ?: "",
                                                        position = index
                                                    )
                                                    onFixtureClick(fixture)
                                                },
                                                fixtureType = FixtureType.TEAMS
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (showSheet) {
                        DatePickerBottomSheet(
                            onDismiss = {
                                showSheet = false
                            },
                            matchDate = {
                                viewModel.updateDate(it)
                            })
                    }
                }


            })
    }
}

@Composable
private fun SearchIdlePrompt(
    modifier: Modifier = Modifier,
    trendingPlayers: List<Player> = emptyList(),
    onPlayerClick: (PlayerNav) -> Unit = {}
) {
    // Only the Players chip has a real "trending" data source to draw from (the same
    // suggested-players list the onboarding flow uses) — other chip types fall back to the
    // plain prompt rather than fabricating trending teams/leagues/matches with no backing data.
    if (trendingPlayers.isNotEmpty()) {
        Column(modifier = modifier.padding(top = 16.dp)) {
            Text(
                text = stringResource(id = R.string.trending_players),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            MinSpace()
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(trendingPlayers, key = { it.id ?: it.hashCode() }) { player ->
                    TrendingPlayerChip(
                        player = player,
                        onClick = {
                            onPlayerClick(
                                PlayerNav(
                                    id = player.id.toStringOrEmpty(),
                                    name = player.name.toStringOrEmpty(),
                                    logo = player.photo.toStringOrEmpty()
                                )
                            )
                        }
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color(0xFFBBC2B7)
            )
            MinSpace()
            Text(
                text = stringResource(id = R.string.search_idle_prompt),
                textAlign = TextAlign.Center,
                color = Color(0xFF8A8A8A)
            )
        }
    }
}

@Composable
private fun TrendingPlayerChip(player: Player, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, Color(0xFFDDDDDD), RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        FootImage(
            url = player.photo.toStringOrEmpty(),
            contentDescription = player.name.toStringOrEmpty(),
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = player.name.toStringOrEmpty(),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun LeagueItem(league: League?, onLeagueClick: (League) -> Unit) {
    ListItemCard(
        logo = league?.logo,
        title = "${league?.country.orEmpty()} - ${league?.name.orEmpty()}",
        onClick = { league?.let { onLeagueClick(it) } })
}

@Composable
fun PlayerItem(player: PlayerProfile.Response.Player?, onPlayerClick: (PlayerNav) -> Unit) {
    ListItemCard(
        logo = player?.photo, title = player?.name.orEmpty(), onClick = {
            onPlayerClick(
                PlayerNav(
                    id = player?.id.toStringOrEmpty(),
                    name = player?.name.orEmpty(),
                    logo = player?.photo.orEmpty()
                )
            )
        })
}

@Composable
fun TeamItem(team: Team?, onTeamClick: (TeamNav?) -> Unit) {
    ListItemCard(
        logo = team?.logo, title = team?.name.orEmpty(), onClick = {
            onTeamClick(
                TeamNav(
                    id = team?.id.toStringOrEmpty(),
                    name = team?.name.orEmpty(),
                    logo = team?.logo.orEmpty()
                )
            )
        })
}

@Composable
fun ListItemCard(
    logo: String?, title: String, onClick: () -> Unit
) {
    F11Card(
        onClick = onClick, modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Spacer(modifier = Modifier.size(20.dp))
            FootImage(
                url = logo.orEmpty(), modifier = Modifier.size(30.dp), contentDescription = "Image"
            )
            Spacer(modifier = Modifier.size(10.dp))
            Text(text = title)
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "ListItemCard (Light)", showBackground = true)
@Preview(
    name = "ListItemCard (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun ListItemCardPreview() {
    FootballTheme {
        Surface {
            ListItemCard(
                logo = null,
                title = "Manchester United",
                onClick = {}
            )
        }
    }
}

@Preview(name = "SearchScreen Loading (Light)", showBackground = true)
@Preview(
    name = "SearchScreen Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun SearchLoadingPreview() {
    FootballTheme {
        Surface {
            ShimmerLoading(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp)
                    .height(100.dp)
            )
        }
    }
}

