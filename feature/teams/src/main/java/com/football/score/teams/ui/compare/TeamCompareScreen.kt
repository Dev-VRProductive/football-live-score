package com.football.score.teams.ui.compare

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.R
import com.football.common.result.Result
import com.football.model.FixtureH2H
import com.football.model.Fixtures
import com.football.model.Leagues
import com.football.model.StatComparisonRow
import designsystem.F11Card
import designsystem.component.FootImage
import designsystem.theme.isAppInDarkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamCompareScreen(
    onBack: () -> Unit,
    onSelectTeamClick: (slot: Int, leagueId: Int, currentTeamId: String) -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    viewModel: TeamCompareViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isDark = isAppInDarkTheme()

    val bgColor = if (isDark) Color(0xFF0F1117) else Color(0xFFF4F5F7)
    val cardBg = if (isDark) Color(0xFF1A1C23) else Color.White
    val textPrimary = if (isDark) Color.White else Color(0xFF111827)
    val textSecondary = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val dividerColor = if (isDark) Color(0xFF262833) else Color(0xFFE5E7EB)

    val team1Color = Color(0xFFE53935) // Red accent
    val team2Color = Color(0xFF1E88E5) // Blue accent

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = textPrimary
                )
            }
            Text(
                text = stringResource(R.string.team_vs_team),
                color = textPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val hasTeam2 = uiState.team2 != null && uiState.team2?.id?.isNotEmpty() == true

            // Header: Two Team Cards side by side
            item(key = "header_cards", contentType = "header_cards") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Team 1 Card
                    TeamCard(
                        modifier = Modifier.weight(1f),
                        team = uiState.team1,
                        cardBg = cardBg,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        isDark = isDark,
                        onSwapClick = {
                            onSelectTeamClick(1, uiState.team1.selectedLeague?.league?.id ?: 0, uiState.team2?.id.orEmpty())
                        },
                        onLeagueSeasonSelect = { league, season ->
                            viewModel.selectLeagueSeason(1, league, season)
                        }
                    )

                    // Team 2 Card
                    if (hasTeam2) {
                        TeamCard(
                            modifier = Modifier.weight(1f),
                            team = uiState.team2!!,
                            cardBg = cardBg,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            isDark = isDark,
                            onSwapClick = {
                                onSelectTeamClick(2, uiState.team2?.selectedLeague?.league?.id ?: 0, uiState.team1.id)
                            },
                            onLeagueSeasonSelect = { league, season ->
                                viewModel.selectLeagueSeason(2, league, season)
                            }
                        )
                    } else {
                        EmptyTeamCard(
                            modifier = Modifier.weight(1f),
                            cardBg = cardBg,
                            textSecondary = textSecondary,
                            isDark = isDark,
                            onClick = {
                                onSelectTeamClick(2, uiState.team1.selectedLeague?.league?.id ?: 0, uiState.team1.id)
                            }
                        )
                    }
                }
            }

            // Head to Head: Previous matches (N) - shown when both teams are selected
            if (hasTeam2) {
                item(key = "h2h_summary", contentType = "h2h_summary") {
                    val h2h = (uiState.h2hResult as? Result.Success)?.data?.header?.header
                    H2HSummarySection(
                        header = h2h,
                        team1Color = team1Color,
                        team2Color = team2Color,
                        cardBg = cardBg,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary
                    )
                }
            }

            // Top Stats Section
            if (uiState.topStats.isNotEmpty()) {
                item(key = "top_stats", contentType = "stat_section") {
                    StatSectionCard(
                        sectionTitle = stringResource(R.string.top_stats),
                        rows = uiState.topStats,
                        hasTeam2 = hasTeam2,
                        team1Color = team1Color,
                        team2Color = team2Color,
                        cardBg = cardBg,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        dividerColor = dividerColor
                    )
                }
            }

            // Attack Section
            if (uiState.attackStats.isNotEmpty()) {
                item(key = "attack_stats", contentType = "stat_section") {
                    StatSectionCard(
                        sectionTitle = stringResource(R.string.attack),
                        rows = uiState.attackStats,
                        hasTeam2 = hasTeam2,
                        team1Color = team1Color,
                        team2Color = team2Color,
                        cardBg = cardBg,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        dividerColor = dividerColor
                    )
                }
            }

            // Defence Section
            if (uiState.defenceStats.isNotEmpty()) {
                item(key = "defence_stats", contentType = "stat_section") {
                    StatSectionCard(
                        sectionTitle = stringResource(R.string.defence),
                        rows = uiState.defenceStats,
                        hasTeam2 = hasTeam2,
                        team1Color = team1Color,
                        team2Color = team2Color,
                        cardBg = cardBg,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        dividerColor = dividerColor
                    )
                }
            }

            // Discipline Section
            if (uiState.disciplineStats.isNotEmpty()) {
                item(key = "discipline_stats", contentType = "stat_section") {
                    StatSectionCard(
                        sectionTitle = stringResource(R.string.discipline),
                        rows = uiState.disciplineStats,
                        hasTeam2 = hasTeam2,
                        team1Color = team1Color,
                        team2Color = team2Color,
                        cardBg = cardBg,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        dividerColor = dividerColor
                    )
                }
            }

            // Upcoming Matches Section
            if (hasTeam2 && uiState.upcomingMatches.isNotEmpty()) {
                item(key = "upcoming_matches", contentType = "upcoming_matches") {
                    UpcomingMatchesCard(
                        matches = uiState.upcomingMatches,
                        cardBg = cardBg,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        dividerColor = dividerColor,
                        onFixtureClick = onFixtureClick
                    )
                }
            }

            item(key = "bottom_spacer", contentType = "spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun TeamCard(
    modifier: Modifier,
    team: ComparableTeam,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color,
    isDark: Boolean,
    onSwapClick: () -> Unit,
    onLeagueSeasonSelect: (Leagues.Response, Leagues.Response.Season) -> Unit
) {
    var leagueMenuExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        F11Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardBg)
                    .padding(12.dp)
            ) {
                // Swap Icon button in top-right
                IconButton(
                    onClick = onSwapClick,
                    modifier = Modifier
                        .size(28.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "Swap Team",
                        tint = textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FootImage(
                        url = team.logo,
                        modifier = Modifier.size(44.dp),
                        contentDescription = team.name
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = team.name,
                        color = textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Form dots (Last 5 matches)
                    FormDotsRow(form = team.form)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // League / Season selector button
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(cardBg)
                    .clickable { leagueMenuExpanded = true }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val league = team.selectedLeague?.league
                val season = team.selectedSeason

                if (league?.logo?.isNotEmpty() == true) {
                    FootImage(
                        url = league.logo,
                        modifier = Modifier.size(16.dp),
                        contentDescription = league.name.orEmpty()
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = league?.name ?: "League",
                        color = textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val seasonYear = season?.year
                    if (seasonYear != null) {
                        Text(
                            text = "$seasonYear/${seasonYear + 1}",
                            color = textSecondary,
                            fontSize = 10.sp
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Select League",
                    tint = textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }

            DropdownMenu(
                expanded = leagueMenuExpanded,
                onDismissRequest = { leagueMenuExpanded = false },
                modifier = Modifier.background(cardBg)
            ) {
                team.leagues.forEach { leg ->
                    leg.seasons?.forEach { sea ->
                        val sYear = sea?.year
                        if (sYear != null) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${leg.league?.name.orEmpty()} ($sYear/${sYear + 1})",
                                        color = textPrimary,
                                        fontSize = 12.sp
                                    )
                                },
                                onClick = {
                                    leagueMenuExpanded = false
                                    onLeagueSeasonSelect(leg, sea)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyTeamCard(
    modifier: Modifier,
    cardBg: Color,
    textSecondary: Color,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Column(modifier = modifier) {
        F11Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardBg)
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_team_crest_placeholder),
                        contentDescription = stringResource(R.string.select_team),
                        tint = textSecondary.copy(alpha = 0.6f),
                        modifier = Modifier.size(44.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = stringResource(R.string.select_team),
                        color = Color(0xFF00C853),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Placeholder disabled dropdown
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(cardBg.copy(alpha = 0.5f))
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = textSecondary.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun FormDotsRow(form: List<Char>) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (form.isEmpty()) {
            repeat(5) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(Color(0xFF616161), CircleShape)
                )
            }
        } else {
            form.forEach { char ->
                val dotColor = when (char.uppercaseChar()) {
                    'W' -> Color(0xFF00C853)
                    'D' -> Color(0xFF757575)
                    'L' -> Color(0xFFE53935)
                    else -> Color(0xFF757575)
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(dotColor, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun H2HSummarySection(
    header: FixtureH2H.Header?,
    team1Color: Color,
    team2Color: Color,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color
) {
    val total = header?.totalMatches ?: 0
    val w1 = header?.totalHomeWins ?: 0
    val draws = header?.totalDraws ?: 0
    val w2 = header?.totalAwayWins ?: 0

    F11Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBg)
                .padding(16.dp)
        ) {
            Text(
                text = "${stringResource(R.string.previous_matches)} ($total)",
                color = textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3 Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Team 1 wins
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(team1Color, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = w1.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = stringResource(R.string.wins), color = textSecondary, fontSize = 11.sp)
                }

                // Draws
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color(0xFF424242), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = draws.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = stringResource(R.string.draws), color = textSecondary, fontSize = 11.sp)
                }

                // Team 2 wins
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(team2Color, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = w2.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = stringResource(R.string.wins), color = textSecondary, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Segmented proportional bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            ) {
                if (total == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF757575))
                    )
                } else {
                    if (w1 > 0) {
                        Box(
                            modifier = Modifier
                                .weight(w1.toFloat())
                                .height(6.dp)
                                .background(team1Color)
                        )
                    }
                    if (draws > 0) {
                        Box(
                            modifier = Modifier
                                .weight(draws.toFloat())
                                .height(6.dp)
                                .background(Color(0xFF757575))
                        )
                    }
                    if (w2 > 0) {
                        Box(
                            modifier = Modifier
                                .weight(w2.toFloat())
                                .height(6.dp)
                                .background(team2Color)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatSectionCard(
    sectionTitle: String,
    rows: List<StatComparisonRow>,
    hasTeam2: Boolean,
    team1Color: Color,
    team2Color: Color,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color,
    dividerColor: Color
) {
    F11Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBg)
                .padding(vertical = 12.dp)
        ) {
            Text(
                text = sectionTitle,
                color = textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                textAlign = TextAlign.Center
            )

            rows.forEachIndexed { index, row ->
                StatComparisonRowItem(
                    row = row,
                    hasTeam2 = hasTeam2,
                    team1Color = team1Color,
                    team2Color = team2Color,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary
                )
                if (index < rows.size - 1) {
                    HorizontalDivider(
                        color = dividerColor.copy(alpha = 0.5f),
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatComparisonRowItem(
    row: StatComparisonRow,
    hasTeam2: Boolean,
    team1Color: Color,
    team2Color: Color,
    textPrimary: Color,
    textSecondary: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left value
        Box(
            modifier = Modifier.width(60.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (row.leftHighlight && hasTeam2) {
                PillStatBadge(value = row.leftValue, badgeColor = team1Color)
            } else {
                Text(
                    text = row.leftValue,
                    color = textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Center Title
        Text(
            text = row.title,
            color = textSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // Right value
        Box(
            modifier = Modifier.width(60.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (row.rightHighlight && hasTeam2) {
                PillStatBadge(value = row.rightValue, badgeColor = team2Color)
            } else {
                Text(
                    text = row.rightValue,
                    color = textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PillStatBadge(value: String, badgeColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(badgeColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun UpcomingMatchesCard(
    matches: List<Fixtures.Response>,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color,
    dividerColor: Color,
    onFixtureClick: (Fixtures.Response) -> Unit
) {
    F11Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBg)
                .padding(vertical = 12.dp)
        ) {
            Text(
                text = stringResource(R.string.upcoming_matches),
                color = textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                textAlign = TextAlign.Center
            )

            matches.take(5).forEachIndexed { index, fixture ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onFixtureClick(fixture) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Home
                    FootImage(
                        url = fixture.teams?.home?.logo.orEmpty(),
                        modifier = Modifier.size(24.dp),
                        contentDescription = fixture.teams?.home?.name.orEmpty()
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = fixture.teams?.home?.name.orEmpty(),
                        color = textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // VS / Status
                    Text(
                        text = fixture.fixture?.status?.short ?: "vs",
                        color = textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    // Away
                    Text(
                        text = fixture.teams?.away?.name.orEmpty(),
                        color = textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FootImage(
                        url = fixture.teams?.away?.logo.orEmpty(),
                        modifier = Modifier.size(24.dp),
                        contentDescription = fixture.teams?.away?.name.orEmpty()
                    )
                }

                if (index < matches.take(5).size - 1) {
                    HorizontalDivider(
                        color = dividerColor.copy(alpha = 0.5f),
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}
