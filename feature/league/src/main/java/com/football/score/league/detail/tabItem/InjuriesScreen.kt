package com.football.score.league.detail.tabItem

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.football.common.extensions.toDateFormat
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Injuries
import com.football.model.navigation.PlayerNav
import com.football.score.ads.ui.AdmobAdaptiveInline
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.ui.DevicePreviews
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.component.CommonPullToRefresh
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.component.Space
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun InjuriesScreen(
    modifier: Modifier = Modifier,
    leagueId: String,
    onPlayerClick: (PlayerNav) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var injuries by remember { mutableStateOf<Result<Injuries>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val season = viewModel.selectedYear.collectAsState().value.toStringOrEmpty()

    LaunchedEffect(Unit) {
        // Initial fetch
        viewModel.getInjuries(leagueId = leagueId.toInt(), season = season.toInt()).collectLatest {
            injuries = it
        }
    }
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            viewModel.getInjuries(leagueId = leagueId.toInt(), season = season.toInt())
                .collectLatest {
                    injuries = it
                    delay(1000)
                    isRefreshing = false
                }
        }
    }
    LaunchedEffect(Unit) {
        viewModel.getInjuries(leagueId = leagueId.toInt(), season = season.toInt()).collectLatest {
            injuries = it
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (injuries) {
            is Result.Error -> {
                Error(errorType = ErrorType.INJURY)
            }

            is Result.Success -> {
                val schedule = (injuries as Result.Success).data
                if (schedule.response?.isNotEmpty() == true) {
                    InjuryListing(
                        injuries = (injuries as Result.Success).data.response,
                        onPlayerClick = onPlayerClick
                    )
                } else {
                    Error(errorType = ErrorType.INJURY)
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun InjuryListing(
    modifier: Modifier = Modifier,
    injuries: List<Injuries.Response?>?,
    onPlayerClick: (PlayerNav) -> Unit

) {
    injuries?.let {

        LazyColumn {
            items(it) { injury ->
                InjuryItem(injuryItem = injury)
            }
        }
    }
}

@DevicePreviews
@Composable
fun InjuryItem(
    modifier: Modifier = Modifier,
    injuryItem: Injuries.Response? = Injuries.Response(),
    onPlayerClick: (PlayerNav) -> Unit = {}
) {
    injuryItem?.apply {
        Card(modifier = Modifier
            .fillMaxWidth()

            .padding(5.dp), onClick = {
            onPlayerClick.invoke(
                PlayerNav(
                    id = player?.id.toStringOrEmpty(),
                    name = player?.name.toStringOrEmpty(),
                    logo = player?.photo.toStringOrEmpty(),
                    teamId = team?.id.toStringOrEmpty(),
                    teamName = team?.name.toStringOrEmpty()
                )
            )
        }) {
            Column(Modifier.padding(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {

                    SmallTeamIcon(
                        url = team?.logo.toStringOrEmpty(),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(5.dp))
                    Text(
                        text = team?.name.toStringOrEmpty(),
                        modifier = Modifier.weight(0.6f),
                        style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Light)
                    )
                    Text(
                        text = fixture?.date?.toDateFormat().toStringOrEmpty(),
                        modifier = Modifier.weight(0.2f),
                        textAlign = TextAlign.End,
                        style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Light)
                    )

                }
                MinSpace()

                Row {

                    AsyncImage(
                        model = player?.photo.toStringOrEmpty(),
                        "Injured Player photo",
                        modifier = Modifier
                            .size(55.dp)
                            .clip(CircleShape)
                    )

                    Space()

                    Column {
                        Text(text = player?.name.toStringOrEmpty())
                        Spacer(modifier = Modifier.size(5.dp))

                        Text(
                            text = player?.reason.toStringOrEmpty(),
                            fontSize = 16.sp,
                            style = TextStyle(fontWeight = FontWeight.Light)
                        )
                    }
                }
            }
        }
    }
}