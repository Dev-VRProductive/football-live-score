package com.football.score.league.detail.tabItem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toDateFormat
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Injuries
import com.football.model.navigation.PlayerNav
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.ui.DevicePreviews
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.SmallTeamIcon
import designsystem.component.Space
import designsystem.theme.FootballTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun InjuriesScreen(
    modifier: Modifier = Modifier,
    onPlayerClick: (PlayerNav) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var injuries by remember { mutableStateOf<Result<Injuries>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val season = viewModel.selectedYear.collectAsState().value.toStringOrEmpty()
    viewModel.logEvent(AnalyticsEvent.TabName.INJURIES)

    LaunchedEffect(Unit) {
        // Initial fetch
        viewModel.getInjuries(leagueId = viewModel.leagueId, season = season)
            .collectLatest {
                injuries = it
            }
    }
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            viewModel.getInjuries(leagueId = viewModel.leagueId, season = season)
                .collectLatest {
                    injuries = it
                    delay(1000)
                    isRefreshing = false
                }
        }
    }


    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (injuries) {
            is Result.Error -> {
                InjuriesError((injuries as Result.Error).exception, onRetry = onRefresh)
            }

            is Result.Success -> {
                val schedule = (injuries as Result.Success).data
                if (schedule.response?.isNotEmpty() == true) {
                    InjuryListing(
                        injuries = (injuries as Result.Success).data.response,
                        onPlayerClick = onPlayerClick
                    )
                } else {
                    InjuriesError(onRetry = onRefresh)
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun InjuriesError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
    ItemError(
        type = stringResource(R.string.league),
        item = stringResource(R.string.injuries),
        onRetry = onRetry,
        throwable = throwable
    )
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
        F11Card(
            modifier = Modifier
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

                    FootImage(
                        url = player?.photo.toStringOrEmpty(),
                        contentDescription = "Injured Player photo",
                        modifier = Modifier
                            .size(55.dp)
                            .clip(CircleShape),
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

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Injuries Loading (Light)", showBackground = true)
@Preview(
    name = "Injuries Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun InjuriesLoadingPreview() {
    FootballTheme {
        Surface {
            designsystem.component.CommonPullToRefresh(isRefreshing = false, onRefresh = {}) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        }
    }
}

@Preview(name = "InjuryItem", showBackground = true)
@Composable
fun InjuryItemPreview() {
    FootballTheme {
        Surface {
            InjuryItem()
        }
    }
}