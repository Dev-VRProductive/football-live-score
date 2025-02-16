package com.football.score.matches.ui.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.model.League
import com.football.model.Leagues
import com.football.model.PlayerProfile
import com.football.model.Team
import com.football.model.Teams
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.F11Card
import designsystem.component.FootImage
import designsystem.component.NiaFilterChip


@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    onLeagueClick: (League) -> Unit,
    onTeamClick: (TeamNav?) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onBack: () -> Unit, viewModel: SearchViewModel = hiltViewModel()
) {
    var query by remember { mutableStateOf("") }
    var isActive by remember { mutableStateOf(true) }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(isActive) {
        if (isActive) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    val chipItems = listOf(
        stringResource(id = R.string.teams),
        stringResource(id = R.string.leagues),
        stringResource(id = R.string.players),
    )
    val defaultType = viewModel.getType(viewModel.search.type, chipItems)
    var selectedChip by remember { mutableStateOf(defaultType) }
    val result by viewModel.items.collectAsState(initial = emptyList())
    val error by viewModel.error.collectAsState(initial = false)
    if (selectedChip == chipItems[0]) {
        viewModel.searchTeam(query)
    } else if (selectedChip == chipItems[1]) {
        viewModel.searchLeague(query)
    } else if (selectedChip == chipItems[2]) {
        viewModel.searchPlayer(query)
    }
    Column(modifier = Modifier) {
        SearchBar(
            inputField = {
                SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = { query = it },
                    onSearch = { /* Perform search */
                        keyboardController?.hide()
                    },
                    expanded = isActive,
                    onExpandedChange = { isActive = it },
                    enabled = true,
                    placeholder = { Text("Search") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search Icon")
                    },
                    trailingIcon = {
                        Text(
                            text = stringResource(id = R.string.cancel),
                            modifier = Modifier
                                .padding(end = 5.dp)
                                .clickable {
                                    query = ""
                                    keyboardController?.hide()
                                    onBack.invoke()
                                }
                        )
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
                LazyColumn {
                    stickyHeader {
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
                                    label = { Text(chip) },
                                )
                            }
                        }
                    }
                    item {
                        if (error) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Error(
                                    modifier = Modifier.align(Alignment.Center),
                                    errorType = ErrorType.NoResult,
                                    message = stringResource(
                                        id = R.string.no_result_found_for,
                                        query
                                    )
                                )
                            }
                        }

                    }

                    items(result) {
                        if (it != null) {
                            when (it) {
                                is Leagues.Response -> {
                                    LeagueItem(fixture = it, onLeagueClick = onLeagueClick)
                                }

                                is Teams.Response -> {
                                    TeamItem(team = it.team, onTeamClick = onTeamClick)
                                }

                                is PlayerProfile.Response -> {
                                    PlayerItem(player = it.player, onPlayer = onPlayerClick)
                                }
                            }
                        }
                    }
                }
            }
        )
    }

}

@Composable
fun LeagueItem(
    modifier: Modifier = Modifier, fixture: Leagues.Response, onLeagueClick: (League) -> Unit
) {
    F11Card(
        onClick = { fixture.league?.let { onLeagueClick.invoke(it) } },
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Spacer(modifier = Modifier.size(20.dp))
                FootImage(
                    url = fixture.league?.logo.toStringOrEmpty(),
                    modifier = Modifier.size(30.dp),
                    contentDescription = "League"
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(text = "${fixture.country?.name.toStringOrEmpty()} - ${fixture.league?.name.toStringOrEmpty()}")
            }

        }
    }

}

@Composable
fun PlayerItem(
    modifier: Modifier = Modifier,
    player: PlayerProfile.Response.Player?,
    onPlayer: (PlayerNav) -> Unit
) {
    F11Card(
        onClick = {
            onPlayer.invoke(
                PlayerNav(
                    id = player?.id.toStringOrEmpty(),
                    name = player?.name.toStringOrEmpty(),
                    logo = player?.photo.toStringOrEmpty()
                )
            )
        },
        modifier = Modifier.padding(10.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Spacer(modifier = Modifier.size(20.dp))
                FootImage(
                    url = player?.photo.toStringOrEmpty(),
                    modifier = Modifier.size(30.dp),
                    contentDescription = "League"
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(text = player?.name.toStringOrEmpty())
            }

        }
    }

}

@Composable
fun TeamItem(
    modifier: Modifier = Modifier, team: Team?, onTeamClick: (TeamNav?) -> Unit
) {
    F11Card(
        onClick = {
            onTeamClick.invoke(
                TeamNav(
                    id = team?.id.toStringOrEmpty(),
                    name = team?.name,
                    logo = team?.logo
                )
            )
        },
        modifier = Modifier.padding(10.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Spacer(modifier = Modifier.size(20.dp))
                FootImage(
                    url = team?.logo.toStringOrEmpty(),
                    modifier = Modifier.size(30.dp),
                    contentDescription = "League"
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(text = team?.name.toStringOrEmpty())
            }

        }
    }

}


