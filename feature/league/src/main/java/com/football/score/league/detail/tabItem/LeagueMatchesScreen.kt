package com.football.score.league.detail.tabItem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent
import com.football.common.FixtureType
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.DateHeader
import com.football.model.Fixtures
import com.football.model.ListItem
import com.football.model.MatchUiModel
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.ui.ItemError
import com.football.ui.MatchItem
import com.football.ui.stability.StableMatchUiModel
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.ShimmerLoading
import designsystem.theme.FootballTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun LeagueMatchesScreen(
    modifier: Modifier = Modifier,
    viewModel: LeagueDetailViewModel = hiltViewModel(),
    onFixtureClick: (Fixtures.Response) -> Unit
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var fixtures by remember { mutableStateOf<Result<List<ListItem>>>(Result.Loading()) }
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val season = selectedYear.toStringOrEmpty()

    LaunchedEffect(Unit) {
        viewModel.logEvent(AnalyticsEvent.TabName.MATCHES)
    }

    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(season) {
        if (season.isNotEmpty()) {
            fixtures = Result.Loading()
            viewModel.getMatches(leagueId = viewModel.leagueId, season = season)
                .collectLatest { result ->
                    fixtures = result
                }
        }
    }
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            if (season.isNotEmpty()) {
                viewModel.getMatches(leagueId = viewModel.leagueId, season = season)
                    .collectLatest { result ->
                        fixtures = result
                        delay(1000)
                        isRefreshing = false
                    }
            } else {
                isRefreshing = false
            }
        }
    }

    CommonPullToRefresh(isRefreshing, onRefresh) {
        when (fixtures) {
            is Result.Error -> {
                LeagueMatchError(
                    throwable = (fixtures as Result.Error).exception,
                    onRetry = onRefresh
                )
            }

            is Result.Success -> {
                val allItems = (fixtures as Result.Success).data
                if (allItems.isNotEmpty()) {
                    LeagueMatchesContent(
                        allItems = allItems,
                        onFixtureClick = onFixtureClick
                    )
                } else {
                    LeagueMatchError(onRetry = onRefresh)
                }
            }

            is Result.Loading -> {
                ShimmerLoading(
                    modifier = Modifier
                        .size(Dp.Infinity, 100.dp)
                        .padding(5.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Content
// ---------------------------------------------------------------------------

@Composable
private fun LeagueMatchesContent(
    allItems: List<ListItem>,
    onFixtureClick: (Fixtures.Response) -> Unit
) {
    val allMatches = remember(allItems) { allItems.filterIsInstance<MatchUiModel>() }

    val allRounds = remember(allMatches) {
        allMatches.mapNotNull { it.originalData.league?.round }
            .distinct()
            .sortedWith(compareBy {
                Regex("\\d+").find(it)?.value?.toIntOrNull() ?: Int.MAX_VALUE
            })
    }

    val allTeams = remember(allMatches) {
        (allMatches.map { it.homeTeamName } + allMatches.map { it.awayTeamName })
            .distinct()
            .sorted()
    }

    var selectedRound by remember { mutableStateOf<String?>(null) }
    var selectedTeam by remember { mutableStateOf<String?>(null) }

    val filteredItems = remember(allItems, selectedRound, selectedTeam) {
        buildFilteredList(allItems, selectedRound, selectedTeam)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FilterRow(
            rounds = allRounds,
            teams = allTeams,
            selectedRound = selectedRound,
            selectedTeam = selectedTeam,
            onRoundSelected = { selectedRound = if (it == selectedRound) null else it },
            onTeamSelected = { selectedTeam = if (it == selectedTeam) null else it }
        )

        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No matches for selected filter",
                    style = TextStyle(color = Color.Gray, fontSize = 14.sp)
                )
            }
        } else {
            LeagueMatchList(items = filteredItems, onFixtureClick = onFixtureClick)
        }
    }
}

// ---------------------------------------------------------------------------
// Custom list — date group headers + plain match cards (no date/league inside)
// ---------------------------------------------------------------------------

@Composable
private fun LeagueMatchList(
    items: List<ListItem>,
    onFixtureClick: (Fixtures.Response) -> Unit
) {
    val listState = rememberLazyListState()

    // Group consecutive matches under their date header
    data class DateGroup(val dateLabel: String, val matches: List<MatchUiModel>)

    val groups = remember(items) {
        val result = mutableListOf<DateGroup>()
        var currentDate = ""
        var currentMatches = mutableListOf<MatchUiModel>()
        items.forEach { item ->
            when (item) {
                is DateHeader -> {
                    if (currentMatches.isNotEmpty()) {
                        result.add(DateGroup(currentDate, currentMatches.toList()))
                        currentMatches = mutableListOf()
                    }
                    currentDate = item.date
                }

                is MatchUiModel -> currentMatches.add(item)
                else -> Unit
            }
        }
        if (currentMatches.isNotEmpty()) result.add(DateGroup(currentDate, currentMatches.toList()))
        result
    }

    // Scroll to bottom (upcoming) on first load
    LaunchedEffect(groups.size) {
        if (groups.isNotEmpty()) listState.scrollToItem(groups.size - 1)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 8.dp)
    ) {
        itemsIndexed(
            groups,
            key = { index, group -> "group_${group.dateLabel}_$index" }) { index, group ->
            F11Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Column {
                    // Date header inside the card
                    Text(
                        text = group.dateLabel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(top = 10.dp, bottom = 4.dp),
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    HorizontalDivider(thickness = 0.5.dp)

                    // All matches for this date
                    group.matches.forEachIndexed { index, match ->
                        MatchItem(
                            fixtureItem = StableMatchUiModel(match),
                            onFixtureClick = onFixtureClick,
                            fixtureType = FixtureType.LISTING
                        )
                        if (index < group.matches.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                thickness = 0.5.dp
                            )
                        }
                    }
                }
            }
        }
    }
}


// ---------------------------------------------------------------------------
// Filters
// ---------------------------------------------------------------------------

@Composable
private fun FilterRow(
    rounds: List<String>,
    teams: List<String>,
    selectedRound: String?,
    selectedTeam: String?,
    onRoundSelected: (String) -> Unit,
    onTeamSelected: (String) -> Unit
) {
    var showRoundDropdown by remember { mutableStateOf(false) }
    var showTeamDropdown by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ── Round chip ──────────────────────────────────
            if (rounds.isNotEmpty()) {
                Box {
                    FilterChip(
                        selected = selectedRound != null,
                        onClick = { showRoundDropdown = !showRoundDropdown },
                        label = { Text(formatRoundLabel(selectedRound) ?: "Round", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedRound != null,
                            selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                    )
                    DropdownMenu(
                        expanded = showRoundDropdown,
                        onDismissRequest = { showRoundDropdown = false },
                        modifier = Modifier
                            .heightIn(max = 300.dp)
                            .width(180.dp)
                    ) {
                        if (selectedRound != null) {
                            DropdownMenuItem(
                                text = { Text("All Rounds") },
                                onClick = {
                                    onRoundSelected(selectedRound); showRoundDropdown = false
                                }
                            )
                            HorizontalDivider()
                        }
                        rounds.forEach { round ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        formatRoundLabel(round) ?: round,
                                        fontWeight = if (round == selectedRound) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = { onRoundSelected(round); showRoundDropdown = false }
                            )
                        }
                    }
                }
            }

            // ── Team chip ───────────────────────────────────
            if (teams.isNotEmpty()) {
                Box {
                    FilterChip(
                        selected = selectedTeam != null,
                        onClick = { showTeamDropdown = !showTeamDropdown },
                        label = { Text(selectedTeam ?: "Team", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedTeam != null,
                            selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                    )
                    DropdownMenu(
                        expanded = showTeamDropdown,
                        onDismissRequest = { showTeamDropdown = false },
                        modifier = Modifier
                            .heightIn(max = 300.dp)
                            .width(180.dp)
                    ) {
                        if (selectedTeam != null) {
                            DropdownMenuItem(
                                text = { Text("All Teams") },
                                onClick = { onTeamSelected(selectedTeam); showTeamDropdown = false }
                            )
                            HorizontalDivider()
                        }
                        teams.forEach { team ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        team,
                                        fontWeight = if (team == selectedTeam) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = { onTeamSelected(team); showTeamDropdown = false }
                            )
                        }
                    }
                }
            }
        }

        // Active filter summary + Clear
        if (selectedRound != null || selectedTeam != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildString {
                        if (selectedRound != null) append(
                            formatRoundLabel(selectedRound) ?: selectedRound
                        )
                        if (selectedRound != null && selectedTeam != null) append(" · ")
                        if (selectedTeam != null) append(selectedTeam)
                    },
                    style = TextStyle(fontSize = 11.sp, color = Color.Gray),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Clear",
                    style = TextStyle(
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .clickable {
                            if (selectedRound != null) onRoundSelected(selectedRound)
                            if (selectedTeam != null) onTeamSelected(selectedTeam)
                        }
                )
            }
        }

        HorizontalDivider(thickness = 0.5.dp)
    }
}

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

/**
 * Filter matches, then regroup by date into [DateHeader] + [MatchUiModel] list.
 */
private fun buildFilteredList(
    items: List<ListItem>,
    roundFilter: String?,
    teamFilter: String?
): List<ListItem> {
    val filtered = items.filterIsInstance<MatchUiModel>().filter { match ->
        val roundOk = roundFilter == null || match.originalData.league?.round == roundFilter
        val teamOk = teamFilter == null ||
                match.homeTeamName == teamFilter || match.awayTeamName == teamFilter
        roundOk && teamOk
    }
    if (filtered.isEmpty()) return emptyList()

    val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val displayFmt = SimpleDateFormat("EEE, MMM dd yyyy", Locale.US)

    val grouped = filtered.groupBy { match ->
        try {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).parse(match.date)
                ?.let { keyFmt.format(it) } ?: match.date.take(10)
        } catch (_: Exception) {
            match.date.take(10)
        }
    }.toSortedMap()

    return buildList {
        grouped.forEach { (dateKey, matches) ->
            val label = try {
                keyFmt.parse(dateKey)?.let { displayFmt.format(it) } ?: dateKey
            } catch (_: Exception) {
                dateKey
            }
            add(DateHeader(date = label))
            addAll(matches)
        }
    }
}

/** "Regular Season - 5" → "Round 5", other strings unchanged */
private fun formatRoundLabel(round: String?): String? {
    round ?: return null
    val m = Regex("Regular Season\\s*-\\s*(\\d+)", RegexOption.IGNORE_CASE).find(round)
    return if (m != null) "Round ${m.groupValues[1]}" else round
}

@Composable
private fun LeagueMatchError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
    ItemError(
        type = stringResource(R.string.league),
        item = stringResource(R.string.match),
        onRetry = onRetry,
        throwable = throwable
    )
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "LeagueMatches Loading (Light)", showBackground = true)
@Preview(
    name = "LeagueMatches Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun LeagueMatchesLoadingPreview() {
    FootballTheme {
        Surface {
            CommonPullToRefresh(isRefreshing = false, onRefresh = {}) {
                ShimmerLoading(
                    modifier = Modifier.padding(5.dp)
                )
            }
        }
    }
}

