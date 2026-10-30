package com.football.score.league.detail.tabItem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun InjuriesScreen(
    modifier: Modifier = Modifier,
    onPlayerClick: (PlayerNav) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var injuries by remember { mutableStateOf<Result<Injuries>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val season = selectedYear.toStringOrEmpty()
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
                    delay(1000.milliseconds)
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

private data class TeamFilterItem(
    val name: String,
    val logo: String
)

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun InjuryListing(
    modifier: Modifier = Modifier,
    injuries: List<Injuries.Response?>?,
    onPlayerClick: (PlayerNav) -> Unit
) {
    injuries?.let { rawList ->
        val validList = remember(rawList) { rawList.filterNotNull() }

        // Extract distinct teams with injuries
        val availableTeams = remember(validList) {
            validList
                .mapNotNull { injury ->
                    injury.team?.name?.takeIf { it.isNotBlank() }?.let { name ->
                        TeamFilterItem(
                            name = name,
                            logo = injury.team?.logo.orEmpty()
                        )
                    }
                }
                .distinctBy { it.name }
                .sortedBy { it.name }
        }

        val countsByTeam = remember(validList) {
            validList.groupingBy { it.team?.name.orEmpty() }.eachCount()
        }

        var selectedTeam by remember { mutableStateOf<String?>(null) }

        // Filter by selected team
        val filteredList = remember(validList, selectedTeam) {
            if (selectedTeam == null) {
                validList
            } else {
                validList.filter { it.team?.name == selectedTeam }
            }
        }

        // Group filtered list by date
        val groupedByDate = remember(filteredList) {
            filteredList.groupBy { injury ->
                val formatted = injury.fixture?.date?.toDateFormat()
                if (!formatted.isNullOrBlank()) formatted else "Other"
            }
        }

        Column(modifier = modifier.fillMaxSize()) {
            // Team filter chips row
            if (availableTeams.size > 1) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = selectedTeam == null,
                            onClick = { selectedTeam = null },
                            label = { Text("All (${validList.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedTeam == null,
                                selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                        )
                    }

                    items(availableTeams, key = { it.name }) { team ->
                        val isSelected = selectedTeam == team.name
                        val count = countsByTeam[team.name] ?: 0
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedTeam = if (isSelected) null else team.name
                            },
                            leadingIcon = {
                                if (team.logo.isNotBlank()) {
                                    SmallTeamIcon(
                                        url = team.logo,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = if (count > 0) "${team.name} ($count)" else team.name,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
                HorizontalDivider(thickness = 0.5.dp)
            }

            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No injuries reported for selected team",
                        style = TextStyle(color = Color.Gray, fontSize = 14.sp)
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    groupedByDate.forEach { (date, injuryList) ->
                        stickyHeader(key = date) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = date,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    style = TextStyle(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }

                        items(injuryList) { injury ->
                            InjuryItem(
                                injuryItem = injury,
                                showDate = false,
                                onPlayerClick = onPlayerClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@DevicePreviews
@Composable
fun InjuryItem(
    modifier: Modifier = Modifier,
    injuryItem: Injuries.Response? = Injuries.Response(),
    showDate: Boolean = true,
    onPlayerClick: (PlayerNav) -> Unit = {}
) {
    injuryItem?.apply {
        F11Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            onClick = {
                onPlayerClick.invoke(
                    PlayerNav(
                        id = player?.id.toStringOrEmpty(),
                        name = player?.name.toStringOrEmpty(),
                        logo = player?.photo.toStringOrEmpty(),
                        teamId = team?.id.toStringOrEmpty(),
                        teamName = team?.name.toStringOrEmpty()
                    )
                )
            }
        ) {
            Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {

                    SmallTeamIcon(
                        url = team?.logo.toStringOrEmpty(),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = team?.name.toStringOrEmpty(),
                        modifier = Modifier.weight(1f),
                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (showDate) {
                        Text(
                            text = fixture?.date?.toDateFormat().toStringOrEmpty(),
                            textAlign = TextAlign.End,
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }

                }
                MinSpace()

                Row(verticalAlignment = Alignment.CenterVertically) {

                    FootImage(
                        url = player?.photo.toStringOrEmpty(),
                        contentDescription = "Injured Player photo",
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape),
                    )

                    Space()

                    Column {
                        Text(
                            text = player?.name.toStringOrEmpty(),
                            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.size(3.dp))

                        Text(
                            text = player?.reason.toStringOrEmpty(),
                            fontSize = 12.sp,
                            style = TextStyle(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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