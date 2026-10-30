package com.football.score.league.detail.tabItem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent.TabName.Companion.PLAYER_STATS
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.model.navigation.PlayerNav
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.BaseLayout
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.SmallRoundIcon
import designsystem.component.SmallSpace
import designsystem.component.TeamMatchesLoading
import designsystem.theme.FootballTheme

@Composable
fun LeaguePlayerStatsScreen(
    modifier: Modifier = Modifier,
    onPlayerClick: (PlayerNav) -> Unit,
    leagueDetailViewModel: LeagueDetailViewModel = hiltViewModel()
) {
    leagueDetailViewModel.logEvent(PLAYER_STATS)
    // Keyed on the season itself, so stats load once it is known and again when it changes
    val selectedYear by leagueDetailViewModel.selectedYear.collectAsStateWithLifecycle()
    LaunchedEffect(selectedYear) {
        selectedYear?.let {
            leagueDetailViewModel.getPlayerStats(
                leagueId = leagueDetailViewModel.leagueId,
                season = it
            )
        }
    }
    val profileState = leagueDetailViewModel.profileState.collectAsStateWithLifecycle(null)

    BaseLayout {
        if (profileState.value == null) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(3) {
                    TeamMatchesLoading(Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)))
                }
            }
        } else if (leagueDetailViewModel.isProfileStatEmpty()) {
            ItemError(
                type = stringResource(R.string.league),
                item = stringResource(R.string.player_stats)
            )
        } else {
            LazyColumn {
                item {
                    Text(
                        stringResource(R.string.top_stats),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp, start = 20.dp), fontSize = 14.sp
                    )
                }
                profileState.value?.apply {
                    items(this.entries.toList()) { item ->
                        if (item.value?.isNotEmpty() == true) {
                            F11Card(
                                Modifier.padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 8.dp,
                                    bottom = 8.dp
                                )
                            ) {
                                Column(modifier = Modifier.padding(4.dp)) {
                                    Row {
                                        SmallSpace()
                                        Text(stringResource(item.key), fontSize = 14.sp)
                                    }
                                    SmallSpace()
                                    item.value?.forEach { leaguePlayerStats ->

                                        Row(
                                            modifier = Modifier
                                                .padding(4.dp)
                                                .clickable {
                                                    leaguePlayerStats.player?.apply {
                                                        onPlayerClick.invoke(
                                                            PlayerNav(
                                                                id.toStringOrEmpty(),
                                                                teamId = "",
                                                                teamName = "",
                                                                name = name.toStringOrEmpty(),
                                                                logo = photo.toStringOrEmpty()
                                                            )
                                                        )
                                                    }
                                                }) {
                                            SmallRoundIcon(
                                                url = leaguePlayerStats.player?.photo.toStringOrEmpty(),
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .align(Alignment.CenterVertically)
                                            )
                                            MinSpace()
                                            Text(
                                                leaguePlayerStats.player?.name.toStringOrEmpty(),
                                                modifier = Modifier
                                                    .weight(0.7f)
                                                    .align(Alignment.CenterVertically),
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.sp
                                            )
                                            FootImage(
                                                url = leaguePlayerStats.team?.logo.toStringOrEmpty(),
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .align(Alignment.CenterVertically),
                                                contentScale = ContentScale.FillBounds
                                            )
                                            MinSpace()
                                            Text(
                                                leaguePlayerStats.itemCount.toStringOrEmpty(),
                                                modifier = Modifier.align(
                                                    Alignment.CenterVertically
                                                ),
                                                fontSize = 12.sp
                                            )
                                        }
                                    }

                                }

                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "LeaguePlayerStats Loading (Light)", showBackground = true)
@Preview(
    name = "LeaguePlayerStats Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun LeaguePlayerStatsLoadingPreview() {
    FootballTheme {
        Surface {
            designsystem.component.BaseLayout {
                androidx.compose.material3.CircularProgressIndicator()
            }
        }
    }
}