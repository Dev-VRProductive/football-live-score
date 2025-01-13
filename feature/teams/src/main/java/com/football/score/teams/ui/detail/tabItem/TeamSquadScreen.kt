package com.football.score.teams.ui.detail.tabItem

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Player
import com.football.model.PlayerSquad
import com.football.model.navigation.PlayerNav
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.component.CommonPullToRefresh
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun TeamSquadScreen(
    modifier: Modifier = Modifier,
    onPlayerClick: ((PlayerNav) -> Unit),
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    LaunchedEffect(teamDetailViewModel.teamDetailInfo.teamId) {
        teamDetailViewModel.logEvent("squad")
    }

    var playerSquadResult by remember { mutableStateOf<Result<PlayerSquad>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            teamDetailViewModel.getTeamSquads(teamDetailViewModel.teamDetailInfo.teamId).collectLatest {
                playerSquadResult = it
                delay(1000)
                isRefreshing = false
            }
        }
    }

    LaunchedEffect(teamDetailViewModel.teamDetailInfo.teamId) {
        // Initial fetch
        teamDetailViewModel.getTeamSquads(teamDetailViewModel.teamDetailInfo.teamId).collectLatest {
            playerSquadResult = it
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (playerSquadResult) {
            is Result.Error -> {
                Error(errorType = ErrorType.SQUADS)
            }

            is Result.Success -> {
                val squad = (playerSquadResult as Result.Success).data.response
                if (squad.isNotEmpty()) {
                    teamDetailViewModel.appendPlayerIds(squad.firstOrNull()?.players)
                    TeamSquadList(squad = squad.firstOrNull(), onPlayerClick = onPlayerClick)
                } else {
                    Error(errorType = ErrorType.SQUADS)
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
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
    Column(
        Modifier
            .fillMaxSize()
            .padding(5.dp)
            .verticalScroll(rememberScrollState())
    ) {

        if (keepers?.isNotEmpty() == true) {
            PlayerList(
                keepers,
                stringResource(id = R.string.keepers),
                teamName = teamName,
                onPlayerClick
            )
        }

        if (defenders?.isNotEmpty() == true) {

            PlayerList(
                defenders,
                stringResource(id = R.string.defenders),
                teamName = teamName,
                onPlayerClick
            )
        }

        if (midFielders?.isNotEmpty() == true) {
            PlayerList(
                midFielders,
                stringResource(id = R.string.midfielders),
                teamName = teamName,
                onPlayerClick
            )

        }

        if (forwards?.isNotEmpty() == true) {
            PlayerList(
                forwards,
                stringResource(id = R.string.forwards),
                teamName = teamName,
                onPlayerClick
            )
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
    if (playerItems.isNullOrEmpty()){
        return
    }
    Card(Modifier.padding(5.dp)) {
        Column(Modifier.padding(10.dp)) {
            Text(text = headerName, fontSize = 16.sp)
            Spacer(modifier = Modifier.size(5.dp))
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
                        Box(Modifier.size(60.dp)) {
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
                                        .clip(CircleShape)
                                        .background(color = Color.Black)
                                        .padding(start = 6.dp, end = 6.dp, top = 3.dp, bottom = 3.dp),
                                    style = TextStyle(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = Color.White
                                    )
                                )

                            }

                        }
                        Spacer(modifier = Modifier.size(15.dp))
                        Column {
                            Text(text = name.toStringOrEmpty())
                            age?.let {
                                Text(text = "$age yrs", fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

        }
    }
}
