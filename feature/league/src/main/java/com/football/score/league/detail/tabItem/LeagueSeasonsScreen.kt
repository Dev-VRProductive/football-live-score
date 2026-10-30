package com.football.score.league.detail.tabItem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.R
import com.football.common.extensions.GreenColor
import com.football.model.Leagues
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.score.league.detail.seasonLabel
import designsystem.component.SmallTeamIcon
import designsystem.component.TeamMatchesLoading
import designsystem.theme.FootballTheme

private val Gold = Color(0xFFFFC83D)

/**
 * Seasons tab: the season being played (with its leader) on top, then every finished season's
 * champion and runner-up, newest first. Cups take their winner from the final, leagues from the
 * final table. Results load as rows come into view.
 */
@Composable
fun LeagueSeasonsScreen(
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {
    val leagueItem by viewModel.leagueItem.collectAsStateWithLifecycle(null)
    val results by viewModel.seasonResults.collectAsStateWithLifecycle()
    val item = leagueItem

    if (item == null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(5) {
                TeamMatchesLoading(Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(12.dp)))
            }
        }
        return
    }

    val isCup = item.league?.type.equals("Cup", ignoreCase = true)
    val seasons = remember(item) { item.seasons.orEmpty().filterNotNull().filter { it.year != null }.sortedByDescending { it.year } }
    val (ongoing, finished) = remember(seasons) { seasons.partition { it.isOngoing() } }
    fun load(season: Leagues.Response.Season) =
        viewModel.loadSeasonResult(season.year!!, isCup, hasStandings = season.coverage?.standings == true)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
    ) {
        ongoing.firstOrNull()?.let { season ->
            item(key = "ongoing") {
                LaunchedEffect(season.year) { load(season) }
                OngoingSeasonCard(season, isCup, loaded = results.containsKey(season.year), result = results[season.year])
                Spacer(Modifier.height(20.dp))
            }
        }
        if (finished.isNotEmpty()) {
            item(key = "champions") {
                Text(
                    text = stringResource(R.string.season_champions),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
                )
            }
        }
        // One card for the champions list: each row draws its slice of the rounded background
        itemsIndexed(finished, key = { _, season -> season.year!! }) { index, season ->
            LaunchedEffect(season.year) { load(season) }
            val top = if (index == 0) 16.dp else 0.dp
            val bottom = if (index == finished.lastIndex) 16.dp else 0.dp
            Column(
                Modifier.background(
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                    RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom),
                )
            ) {
                ChampionRow(season, loaded = results.containsKey(season.year), result = results[season.year])
                if (index != finished.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 12.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                    )
                }
            }
        }
    }
}

@Composable
private fun OngoingSeasonCard(season: Leagues.Response.Season, isCup: Boolean, loaded: Boolean, result: SeasonResult?) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GreenColor.copy(alpha = 0.10f))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(seasonLabel(season.year!!, season), fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.season_in_progress),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = GreenColor,
                modifier = Modifier
                    .background(GreenColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
        // A cup has no leader to show until its final is played
        if (isCup && result == null) return@Column
        Spacer(Modifier.height(12.dp))
        when {
            !loaded -> TeamMatchesLoading(Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(8.dp)))
            result == null -> MutedText(stringResource(R.string.season_no_result))
            else -> Row(verticalAlignment = Alignment.CenterVertically) {
                SmallTeamIcon(url = result.first.logo, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    MutedText(stringResource(if (isCup) R.string.season_champions else R.string.season_leader))
                    Text(result.first.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                ResultDetail(result)
            }
        }
    }
}

/** Season · trophy and champion, with the runner-up underneath · points or final score. */
@Composable
private fun ChampionRow(season: Leagues.Response.Season, loaded: Boolean, result: SeasonResult?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = seasonLabel(season.year!!, season),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.width(58.dp),
        )
        when {
            !loaded -> TeamMatchesLoading(Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(8.dp)))
            result == null -> MutedText(stringResource(R.string.season_no_result), Modifier.weight(1f))
            else -> {
                Box(contentAlignment = Alignment.BottomEnd) {
                    SmallTeamIcon(url = result.first.logo, modifier = Modifier.size(28.dp))
                    Icon(
                        Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = Gold,
                        modifier = Modifier.size(12.dp).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(50)),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(result.first.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    result.second?.let {
                        MutedText("${stringResource(R.string.season_runner_up)} · ${it.name}")
                    }
                }
                ResultDetail(result)
            }
        }
    }
}

@Composable
private fun ResultDetail(result: SeasonResult) {
    val text = result.finalScore ?: result.points?.let { stringResource(R.string.season_points, it) } ?: return
    Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
}

@Composable
private fun MutedText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
        }
    }
}
