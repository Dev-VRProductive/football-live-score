package com.football.score.player.ui.detail.tabItem

import android.util.Log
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.PlayerSquad
import com.football.score.player.ui.detail.PlayerDetailViewModel
import com.football.ui.Error
import com.football.common.R
import designsystem.component.CommonPullToRefresh
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun PlayerCareerScreen(
    modifier: Modifier = Modifier,
    teamId: Int,
    teamDetailViewModel: PlayerDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }

    var playerSquadResult by remember { mutableStateOf<Result<PlayerSquad>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            teamDetailViewModel.getTeamSquads(teamId).collectLatest {
                playerSquadResult = it
                delay(1000)
                isRefreshing = false
            }
        }
    }
    LaunchedEffect(Unit) {
        teamDetailViewModel.getTeamSquads(teamId).collectLatest {
            playerSquadResult = it
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (playerSquadResult) {
            is Result.Error -> {
                Error()
            }

            is Result.Success -> {
                val squad = (playerSquadResult as Result.Success).data.response?.firstOrNull()
                if (squad == null) {
                    Error()
                } else {
                    TeamSquadList(squad = squad)
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun TeamSquadList(modifier: Modifier = Modifier, squad: PlayerSquad.Response?) {
    val keepers = squad?.players?.filter { it?.position == "Goalkeeper" }
    val defenders = squad?.players?.filter { it?.position == "Defender" }
    val midFielders = squad?.players?.filter { it?.position == "Midfielder" }
    val forwards = squad?.players?.filter { it?.position == "Attacker" }
    Column(
        Modifier
            .fillMaxSize()
            .padding(5.dp)
            .verticalScroll(rememberScrollState())
    ) {

        PlayerList(keepers, stringResource(id = R.string.keepers))


        PlayerList(defenders, stringResource(id = R.string.defenders))


        PlayerList(midFielders, stringResource(id = R.string.midfielders))


        PlayerList(forwards, stringResource(id = R.string.forwards))


    }
}


@Composable
private fun PlayerList(coaches: List<PlayerSquad.Response.Player?>?, headerName: String) {
    Card(Modifier.padding(5.dp)) {
        Column(Modifier.padding(10.dp)) {
            Text(text = headerName, fontSize = 16.sp)
            Spacer(modifier = Modifier.size(5.dp))
            coaches?.forEach { coach ->
                coach?.apply {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 5.dp)) {
                        AsyncImage(
                            model = photo.toStringOrEmpty(),
                            contentDescription = "Photo",
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.size(15.dp))
                        Column {
                            Text(text = name.toStringOrEmpty())
                            Text(text = "$age yrs", fontSize = 14.sp)
                        }
                    }
                }
            }

        }
    }
}
