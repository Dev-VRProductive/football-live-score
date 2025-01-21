package com.football.score.teams.ui.detail.tabItem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Player
import com.football.model.PlayerSquad
import com.football.model.navigation.PlayerNav
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.ItemError
import designsystem.component.BaseLayout
import kotlinx.coroutines.flow.collectLatest

@Composable
fun TeamSquadScreen(
    modifier: Modifier = Modifier,
    onPlayerClick: ((PlayerNav) -> Unit),
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    teamDetailViewModel.logEvent(AnalyticsEvent.TabName.SQUAD)
    var playerSquadResult by remember { mutableStateOf<Result<PlayerSquad>>(Result.Loading()) }
    LaunchedEffect(teamDetailViewModel.teamDetailInfo.teamId) {
        teamDetailViewModel.getTeamSquads(teamDetailViewModel.teamDetailInfo.teamId).collectLatest {
            playerSquadResult = it
        }
    }

    BaseLayout {

        when (playerSquadResult) {
            is Result.Error -> {
                SquadError()
            }

            is Result.Success -> {
                val squad = (playerSquadResult as Result.Success).data.response
                if (squad.isNotEmpty()) {
                    teamDetailViewModel.appendPlayerIds(squad.firstOrNull()?.players)
                    TeamSquadList(squad = squad.firstOrNull(), onPlayerClick = onPlayerClick)
                } else {
                    SquadError()
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun SquadError() {
    ItemError(
        type = stringResource(R.string.team),
        item = stringResource(R.string.squad)
    )
}

@Composable
fun TeamSquadList(
    modifier: Modifier = Modifier,
    squad: PlayerSquad.Response?,
    onPlayerClick: ((PlayerNav) -> Unit),
) {
    val keepers = squad?.players?.filter { it?.position == "Goalkeeper" }
    val defenders = squad?.players?.filter { it?.position == "Defender" }
    val midFielders = squad?.players?.filter { it?.position == "Midfielder" }
    val forwards = squad?.players?.filter { it?.position == "Attacker" }
    val teamName = squad?.team?.name.toStringOrEmpty()
    LazyVerticalGrid(
        columns = GridCells.Fixed(count = 2),
        modifier = Modifier
            .fillMaxSize()
    ) {

        if (keepers?.isNotEmpty() == true) {
            item {
                PlayerList(
                    keepers,
                    stringResource(id = R.string.keepers),
                    teamName = teamName,
                    onPlayerClick
                )
            }
        }


        if (defenders?.isNotEmpty() == true) {
            item {

                PlayerList(
                    defenders,
                    stringResource(id = R.string.defenders),
                    teamName = teamName,
                    onPlayerClick
                )
            }
        }

        if (midFielders?.isNotEmpty() == true) {
            item {

                PlayerList(
                    midFielders,
                    stringResource(id = R.string.midfielders),
                    teamName = teamName,
                    onPlayerClick
                )
            }

        }

        if (forwards?.isNotEmpty() == true) {
            item {
                PlayerList(
                    forwards,
                    stringResource(id = R.string.forwards),
                    teamName = teamName,
                    onPlayerClick
                )
            }
        }


    }
}


@Composable
private fun PlayerList(
    playerItems: List<Player?>?,
    headerName: String,
    teamName: String,
    onPlayerClick: (PlayerNav) -> Unit
) {
    if (playerItems.isNullOrEmpty()) {
        return
    }
    Column(Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 5.dp)) {
        Text(text = headerName, fontSize = 14.sp)
        playerItems.forEach { playerItem ->
            playerItem?.apply {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable {
                            onPlayerClick.invoke(
                                PlayerNav(
                                    id = id.toStringOrEmpty(),
                                    teamName = teamName.toStringOrEmpty(),
                                    name = name.toStringOrEmpty(),
                                    logo = photo.toStringOrEmpty()
                                )
                            )
                        }
                        .padding(top = 5.dp)) {
                    Box(Modifier.size(50.dp)) {
                        AsyncImage(
                            model = photo.toStringOrEmpty(),
                            contentDescription = "Photo",
                            modifier = Modifier
                                .size(50.dp)
                                .align(Alignment.Center)
                                .clip(CircleShape)
                        )
                        if (number != null) {
                            Text(
                                text = number.toStringOrEmpty(),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .background(color = MaterialTheme.colorScheme.onPrimary,CircleShape)
                                    .border(
                                        border = BorderStroke(1.dp, Color.LightGray),
                                        CircleShape
                                    ).sizeIn(minWidth = 15.dp, minHeight = 15.dp)
                                    ,
                                textAlign = TextAlign.Center,
                                style = TextStyle(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )

                        }

                    }
                    Spacer(modifier = Modifier.size(15.dp))
                    Column(Modifier.align(Alignment.CenterVertically)) {
                        Text(text = name.toStringOrEmpty(), style = TextStyle(fontSize = 14.sp))
                        age?.let {
                            Text(text = "$age yrs", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

    }
}
