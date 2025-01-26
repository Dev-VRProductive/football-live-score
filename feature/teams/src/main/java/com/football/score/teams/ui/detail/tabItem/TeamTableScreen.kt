package com.football.score.teams.ui.detail.tabItem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuItemColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toIntOrDefault
import com.football.common.result.Result
import com.football.model.Leagues
import com.football.model.Standings
import com.football.model.Team
import com.football.score.matches.ui.detail.tabItem.TableListing
import com.football.score.matches.ui.detail.tabItem.TableLoading
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.ItemError
import designsystem.FzCard
import designsystem.component.BaseLayout
import kotlinx.coroutines.flow.collectLatest

@Composable
fun TeamTableScreen(
    modifier: Modifier = Modifier,
    onTeamClick: (Team) -> Unit,
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    teamDetailViewModel.logEvent(AnalyticsEvent.TabName.TABLE)
    BaseLayout {
        TeamTableListing(
            onTeamClick = onTeamClick, teamDetailViewModel = teamDetailViewModel
        )
    }
}

@Composable
fun TeamTableListing(
    modifier: Modifier = Modifier,
    onTeamClick: (Team) -> Unit,
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    val teamLeagues = teamDetailViewModel.teamLeagueSeasons.collectAsStateWithLifecycle(null)
    var leagueExpand by remember { mutableStateOf(false) }
    var selectedLeagueSeason by remember {
        mutableStateOf<Pair<Leagues.Response?, Leagues.Response.Season?>?>(
            null
        )
    }


    var teamStatsResult by remember { mutableStateOf<Result<Standings?>>(Result.Loading()) }

    teamLeagues.value?.let {
        LaunchedEffect(teamLeagues) {
            teamLeagues.value?.let {
                selectedLeagueSeason = it.response?.firstOrNull()?.seasons?.last()
                    ?.let { it1 -> Pair(it.response?.firstOrNull(), it1) }
            }
        }

        LaunchedEffect(selectedLeagueSeason) {
            selectedLeagueSeason?.apply {
                teamDetailViewModel.getStanding(
                    first?.league?.id.toIntOrDefault(), second?.year.toIntOrDefault()
                ).collectLatest {
                    teamStatsResult = it
                }
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = 10.dp, start = 5.dp, end = 5.dp)
        ) {
            Box(
                Modifier.fillMaxWidth()
            ) {
                FzCard(onClick = {
                    leagueExpand = !leagueExpand
                }) {
                    selectedLeagueSeason?.let { it1 -> SelectLeagueItem(it1) }
                }

                DropdownMenu(
                    expanded = leagueExpand,
                    onDismissRequest = { leagueExpand = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    teamLeagues.value?.response?.forEach { item ->
                        item?.seasons?.forEach {
                            DropdownMenuItem(
                                onClick = {
                                    leagueExpand = false

                                },
                                modifier = Modifier.background(MaterialTheme.colorScheme.onPrimary),
                                text = {
                                    SelectLeagueItem(Pair(item, it)) {
                                        selectedLeagueSeason = it
                                        leagueExpand = false
                                    }
                                })
                        }
                    }
                }

            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when (teamStatsResult) {
                    is Result.Error -> {
                        SquadError()
                    }

                    is Result.Loading -> {
                        TableLoading(
                            modifier = Modifier
                                .padding(5.dp) // Adjust size as needed
                        )
                    }

                    is Result.Success -> {
                        val data = (teamStatsResult as Result.Success).data?.response
                        if (!data.isNullOrEmpty()) {
                            TableListing(
                                standing = data,
                                onTeamClick = onTeamClick,
                                teamId = teamDetailViewModel.teamDetailInfo.teamId
                            )
                        } else {
                            SquadError()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SquadError() {
    ItemError(
        type = stringResource(R.string.team),
        item = stringResource(R.string.table)
    )
}
