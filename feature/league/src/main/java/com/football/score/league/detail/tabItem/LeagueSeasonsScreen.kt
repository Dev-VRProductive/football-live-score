package com.football.score.league.detail.tabItem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.extensions.toStringOrEmpty
import com.football.model.Leagues
import com.football.model.Standings
import com.football.score.league.detail.LeagueDetailViewModel
import designsystem.F11Card
import designsystem.component.SmallTeamIcon
import designsystem.component.TeamMatchesLoading
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest

/**
 * Seasons tab for the League Detail screen.
 * - Lists all seasons in reverse order (newest first).
 * - Loads winner (rank 1) and runner-up (rank 2) via standings for the last 5 seasons.
 * - Highlights the current season.
 */
@Composable
fun LeagueSeasonsScreen(
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {
    val leagueItem by viewModel.leagueItem.collectAsStateWithLifecycle(null)
    val seasons = leagueItem?.seasons ?: emptyList()

    // Map: year -> (winner, runnerUp) once loaded
    val seasonWinners =
        remember { mutableStateMapOf<Int, Pair<Standings.Response.League.Standing?, Standings.Response.League.Standing?>?>() }



    if (leagueItem == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(5) {
                TeamMatchesLoading(
                    Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val sorted = seasons.sortedByDescending { it?.year }
        items(sorted) { season ->
            season ?: return@items
            val year = season.year ?: return@items

            LaunchedEffect(year) {
                if (season.coverage?.standings == true && seasonWinners[year] == null) {
                    viewModel.getStanding(viewModel.leagueId, year.toString())
                        .collectLatest { result ->
                            when (result) {
                                is com.football.common.result.Result.Success -> {
                                    val flat = result.data.response
                                        ?.flatMap { it?.league?.standings.orEmpty() }
                                        ?.flatten()
                                        ?.sortedBy { it.rank }
                                    seasonWinners[year] = Pair(
                                        flat?.firstOrNull { it.rank == 1 },
                                        flat?.firstOrNull { it.rank == 2 }
                                    )
                                }

                                is com.football.common.result.Result.Error -> {
                                    // Stop shimmering on error by setting non-null result
                                    seasonWinners[year] = Pair(null, null)
                                }

                                else -> {
                                    // Handle loading or other states if necessary
                                }
                            }
                        }
                }
            }

            SeasonRow(
                season = season,
                winnerPair = seasonWinners[year]
            )
        }
    }
}

@Composable
private fun SeasonRow(
    season: Leagues.Response.Season,
    winnerPair: Pair<Standings.Response.League.Standing?, Standings.Response.League.Standing?>?
) {
    val isCurrent = season.current == true
    F11Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                    else MaterialTheme.colorScheme.onPrimary
                )
                .padding(12.dp)
        ) {
            // Season header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${season.year ?: ""}",
                        style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    )
                    if (isCurrent) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Current",
                            style = TextStyle(
                                fontSize = 11.sp,
                                color = Color(0xFF4CAF50),
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier
                                .background(
                                    Color(0xFF4CAF50).copy(alpha = 0.15f),
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                // Date range
                val dateLabel = buildString {
                    val start = season.start?.take(7) ?: ""   // "2024-07"
                    val end = season.end?.take(7) ?: ""       // "2025-05"
                    if (start.isNotEmpty()) append(start)
                    if (end.isNotEmpty() && end != start) append(" → $end")
                }
                if (dateLabel.isNotEmpty()) {
                    Text(
                        text = dateLabel,
                        style = TextStyle(fontSize = 12.sp, color = Color.Gray)
                    )
                }
            }

            // Winner / Runner-up rows (only if standings are available)
            if (winnerPair != null) {
                Spacer(Modifier.height(10.dp))
                WinnerRow(
                    rank = 1,
                    standing = winnerPair.first,
                    label = "Winner",
                    iconTint = Color(0xFFFFD700) // Gold
                )
                winnerPair.second?.let {
                    Spacer(Modifier.height(6.dp))
                    WinnerRow(
                        rank = 2,
                        standing = it,
                        label = "Runner-up",
                        iconTint = Color(0xFFAAAAAA) // Silver
                    )
                }
            } else if (season.coverage?.standings == true) {
                // Standings available but loading
                Spacer(Modifier.height(8.dp))
                TeamMatchesLoading(Modifier
                    .fillMaxWidth()
                    .height(36.dp))
            }

            // Coverage badges
            Spacer(Modifier.height(8.dp))
            CoverageBadges(season.coverage)
        }
    }
}

@Composable
private fun WinnerRow(
    rank: Int,
    standing: Standings.Response.League.Standing?,
    label: String,
    iconTint: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(6.dp))
        SmallTeamIcon(
            url = standing?.team?.logo.toStringOrEmpty(),
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = standing?.team?.name.toStringOrEmpty().ifEmpty { "—" },
            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium)
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = label,
            style = TextStyle(fontSize = 12.sp, color = Color.Gray)
        )
    }
}

@Composable
private fun CoverageBadges(coverage: Leagues.Response.Season.Coverage?) {
    coverage ?: return
    val badges = buildList {
        if (coverage.standings == true) add("Standings")
        if (coverage.players == true) add("Players")
        if (coverage.topScorers == true) add("Top Scorers")
        if (coverage.injuries == true) add("Injuries")
        if (coverage.odds == true) add("Odds")
        if (coverage.predictions == true) add("Predictions")
    }
    if (badges.isEmpty()) return
    val badgeBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        badges.take(4).forEach { badge ->
            Text(
                text = badge,
                style = TextStyle(fontSize = 10.sp, color = Color.Gray),
                modifier = Modifier
                    .background(badgeBg, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "LeagueSeasons Loading (Light)", showBackground = true)
@Preview(
    name = "LeagueSeasons Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun LeagueSeasonsLoadingPreview() {
    FootballTheme {
        Surface {
            TeamMatchesLoading(
                modifier = androidx.compose.ui.Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
        }
    }
}

