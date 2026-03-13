package com.football.score.matches.ui.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
import com.football.model.PlayerProfile
import com.football.model.Team
import com.football.model.Teams
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.score.matches.ui.list.MatchItem
import com.football.score.matches.ui.toUiModel
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.F11Card
import designsystem.component.BaseLayout
import designsystem.component.DatePickerBottomSheet
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.NiaFilterChip
import designsystem.component.ShimmerLoading
import designsystem.icon.NiaIcons
import designsystem.theme.FootballTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.delay


@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    onLeagueClick: (League) -> Unit,
    onTeamClick: (TeamNav?) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onBack: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val result by viewModel.items.collectAsStateWithLifecycle(Result.Loading())
    val selectedDate = viewModel.selectedDate.collectAsStateWithLifecycle(null)
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var isActive by remember { mutableStateOf(true) }
    val isClickable = remember { mutableStateOf(true) } // Shared state for all items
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
                viewModel.search.type, chipItems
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
                    onExpandedChange = { isActive = it },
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
                    colors = SearchBarDefaults.colors().inputFieldColors
                )
            },
            expanded = isActive,
            onExpandedChange = { isActive = it },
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
                                    contentDescription = ""
                                )
                                MinSpace()
                                Text(
                                    Utils.getReadableMatchDate(
                                        context = context,
                                        selectedDate.value
                                    ), modifier = Modifier
                                )
                            }
                            MinSpace()
                        }
                    }
                    when (result) {
                        is Result.Error -> {
                            Error(
                                modifier = Modifier.fillMaxSize(),
                                errorType = ErrorType.NoResult,
                                message = stringResource(
                                    id = R.string.no_result_found_for, query
                                )
                            )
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
                            } else {

                                LazyColumn {
                                    items(data) { item ->
                                        when (item) {
                                            is Leagues.Response -> LeagueItem(
                                                item.league, onLeagueClick
                                            )

                                            is Teams.Response -> TeamItem(
                                                item.team,
                                                onTeamClick
                                            )

                                            is PlayerProfile.Response -> PlayerItem(
                                                item.player, onPlayerClick
                                            )

                                            is Fixtures.Response -> MatchItem(
                                                item.toUiModel(), onFixtureClick, isClickable = isClickable, fixtureType = FixtureType.TEAMS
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
@Preview(name = "ListItemCard (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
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
@Preview(name = "SearchScreen Loading (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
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

