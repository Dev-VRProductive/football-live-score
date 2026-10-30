package com.football.score.teams.ui.detail.tabItem


import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.GreenColor
import com.football.common.extensions.RedColor
import com.football.common.extensions.liveMatchesShortTags
import com.football.model.Fixtures
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.ItemError
import designsystem.component.BaseLayout
import designsystem.component.SmallTeamIcon
import designsystem.component.TeamMatchesLoading
import designsystem.theme.FootballTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * The team's season as two cards, like the iOS app: recent results (oldest → newest), then
 * upcoming matches, scrolled so the last played match is in view.
 */
@Composable
fun TeamMatchesScreen(
    modifier: Modifier = Modifier,
    onFixtureClick: ((Fixtures.Response) -> Unit),
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    val teamId = teamDetailViewModel.teamDetailInfo.teamId
    val state by teamDetailViewModel.teamMatches.collectAsStateWithLifecycle()
    LaunchedEffect(teamId) {
        teamDetailViewModel.loadTeamMatches(teamId)
        teamDetailViewModel.logEvent(AnalyticsEvent.TabName.MATCHES)
    }

    BaseLayout {
        when (val current = state) {
            TeamMatchesUiState.Loading -> LazyColumn(Modifier.fillMaxSize()) { items(8) { Loading() } }
            TeamMatchesUiState.Error -> MatchError()
            is TeamMatchesUiState.Success -> {
                val matches = current.matches
                if (matches.recent.isEmpty() && matches.upcoming.isEmpty()) {
                    MatchError()
                } else {
                    TeamMatchesList(matches, teamId.toIntOrNull(), onFixtureClick, modifier)
                }
            }
        }
    }
}

@Composable
private fun TeamMatchesList(
    matches: TeamMatches,
    teamId: Int?,
    onFixtureClick: (Fixtures.Response) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    // Recent header + rows come first, so the last result sits at index recent.size; two rows of
    // context stay above it
    val lastRecentId = matches.recent.lastOrNull()?.fixture?.id
    LaunchedEffect(lastRecentId) {
        if (lastRecentId != null) listState.scrollToItem((matches.recent.size - 2).coerceAtLeast(0))
    }
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
    ) {
        section(R.string.recent_matches, matches.recent, teamId, onFixtureClick)
        if (matches.recent.isNotEmpty() && matches.upcoming.isNotEmpty()) {
            item(key = "gap") { Box(Modifier.height(16.dp)) }
        }
        section(R.string.upcoming_matches, matches.upcoming, teamId, onFixtureClick)
    }
}

private fun LazyListScope.section(
    @StringRes title: Int,
    matches: List<Fixtures.Response>,
    teamId: Int?,
    onFixtureClick: (Fixtures.Response) -> Unit,
) {
    if (matches.isEmpty()) return
    item(key = "header_$title") {
        Text(
            text = stringResource(title),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )
    }
    // One card per section: each row draws its slice of the card's rounded background
    itemsIndexed(matches, key = { index, match -> match.fixture?.id ?: "${title}_$index" }) { index, match ->
        val top = if (index == 0) 16.dp else 0.dp
        val bottom = if (index == matches.lastIndex) 16.dp else 0.dp
        Column(
            Modifier.background(
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom),
            )
        ) {
            TeamMatchRow(match, teamId, onClick = { onFixtureClick(match) })
            if (index != matches.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 12.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                )
            }
        }
    }
}

/**
 * Date and competition on the left, then home · score or kick-off time · away. A played score sits
 * in a green / red / grey pill for this team's win / loss / draw.
 */
@Composable
private fun TeamMatchRow(match: Fixtures.Response, teamId: Int?, onClick: () -> Unit) {
    val kickoff = match.fixture?.timestamp?.let { Instant.ofEpochSecond(it).atZone(ZoneId.systemDefault()) }
    val isToday = kickoff?.toLocalDate() == LocalDate.now()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.width(68.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = kickoff?.toLocalDate()?.let { dateLabel(it) }.orEmpty(),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isToday) GreenColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                maxLines = 1,
            )
            SmallTeamIcon(url = match.league?.logo.orEmpty(), modifier = Modifier.size(16.dp))
        }
        TeamLabel(match.teams?.home, isThisTeam = match.teams?.home?.id == teamId, alignEnd = true, modifier = Modifier.weight(1f))
        Box(Modifier.width(64.dp), contentAlignment = Alignment.Center) {
            MatchCenter(match, teamId, kickoff?.let { it.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)) })
        }
        TeamLabel(match.teams?.away, isThisTeam = match.teams?.away?.id == teamId, alignEnd = false, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun MatchCenter(match: Fixtures.Response, teamId: Int?, time: String?) {
    val status = match.fixture?.status?.short?.uppercase().orEmpty()
    when {
        match.hasStarted() -> {
            val home = match.goals?.home ?: 0
            val away = match.goals?.away ?: 0
            val isLive = status in liveMatchesShortTags()
            val isHome = match.teams?.home?.id == teamId
            val pill = when {
                isLive -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                home == away -> DrawPill
                (if (isHome) home > away else away > home) -> GreenColor
                else -> RedColor
            }
            Text(
                text = "$home - $away",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isLive) GreenColor else Color.White,
                modifier = Modifier
                    .background(pill, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        status == "PST" -> CenterText("PP")
        status == "CANC" -> CenterText("CAN")
        else -> CenterText(time.orEmpty(), MaterialTheme.colorScheme.onSurface)
    }
}

// The shared DrawColor is too light for white text; same grey as the iOS app
private val DrawPill = Color(0xFF8A8A8A)

@Composable
private fun CenterText(text: String, color: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)) {
    Text(text = text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = color, maxLines = 1)
}

@Composable
private fun TeamLabel(team: Fixtures.Response.Teams.Away?, isThisTeam: Boolean, alignEnd: Boolean, modifier: Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, if (alignEnd) Alignment.End else Alignment.Start),
    ) {
        val name: @Composable () -> Unit = {
            Text(
                text = team?.name.orEmpty(),
                fontSize = 13.sp,
                fontWeight = if (isThisTeam) FontWeight.Bold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
        val logo: @Composable () -> Unit = { SmallTeamIcon(url = team?.logo.orEmpty(), modifier = Modifier.size(20.dp)) }
        if (alignEnd) { name(); logo() } else { logo(); name() }
    }
}

/** Today / Tomorrow / Yesterday, else a short date, with the year when it isn't this year. */
@Composable
private fun dateLabel(date: LocalDate): String {
    val today = LocalDate.now()
    return when (date) {
        today -> stringResource(R.string.today)
        today.plusDays(1) -> stringResource(R.string.tomorrow)
        today.minusDays(1) -> stringResource(R.string.yesterday)
        else -> date.format(DateTimeFormatter.ofPattern(if (date.year == today.year) "EEE d MMM" else "d MMM yy"))
    }
}

@Composable
private fun Loading() {
    TeamMatchesLoading(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(5.dp) // Adjust size as needed
    )
}

@Composable
private fun MatchError(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        ItemError(
            type = stringResource(R.string.team),
            item = stringResource(R.string.matches)
        )
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "TeamMatches Loading (Light)", showBackground = true)
@Preview(
    name = "TeamMatches Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun TeamMatchesLoadingPreview() {
    FootballTheme {
        Surface {
            designsystem.component.BaseLayout {
                Loading()
            }
        }
    }
}
