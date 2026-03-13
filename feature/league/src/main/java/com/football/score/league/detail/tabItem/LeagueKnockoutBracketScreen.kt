package com.football.score.league.detail.tabItem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.model.Fixtures
import com.football.score.league.detail.LeagueDetailViewModel
import designsystem.component.ShimmerLoading
import com.football.common.extensions.toStringOrEmpty
import designsystem.component.SmallTeamIcon
import designsystem.theme.FootballTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.tooling.preview.Preview
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.flow.collectLatest

/** Height of one base match slot. All geometry derives from this. */
private val CARD_SLOT_HEIGHT: Dp = 120.dp
/** Width of each round column (match card area). */
private val COLUMN_WIDTH: Dp = 200.dp
/** Gap between round column and connector. */
private val CONNECTOR_WIDTH: Dp = 48.dp
/** Vertical padding top/bottom. */
private val BRACKET_PADDING: Dp = 16.dp
/** Card height (must be < CARD_SLOT_HEIGHT). */
private val CARD_HEIGHT: Dp = 96.dp

@Composable
fun LeagueKnockoutBracketScreen(
    viewModel: LeagueDetailViewModel = hiltViewModel(),
    onFixtureClick: (Fixtures.Response) -> Unit = {}
) {
    var fixturesResult by remember { androidx.compose.runtime.mutableStateOf<com.football.common.result.Result<List<com.football.model.ListItem>>>(com.football.common.result.Result.Loading()) }
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle(null)
    val season = selectedYear.toStringOrEmpty()

    LaunchedEffect(season) {
        if (season.isNotEmpty()) {
            fixturesResult = com.football.common.result.Result.Loading()
            viewModel.getMatches(leagueId = viewModel.leagueId, season = season).collectLatest {
                fixturesResult = it
            }
        }
    }

    if (fixturesResult is com.football.common.result.Result.Loading) {
        ShimmerLoading(modifier = Modifier.fillMaxSize())
        return
    }

    val extractedFixtures = (fixturesResult as? com.football.common.result.Result.Success)?.data ?: emptyList()

    // Filter fixtures for Knockout rounds
    val knockoutFixtures = remember(extractedFixtures) {
        val allFixtures = extractedFixtures.filterIsInstance<com.football.model.MatchUiModel>()
        allFixtures.filter {
            val round = it.originalData.league?.round.orEmpty()
            round.contains("Final", ignoreCase = true) ||
            round.contains("Round of 16", ignoreCase = true) ||
            round.contains("Quarter-final", ignoreCase = true) ||
            round.contains("Semi-final", ignoreCase = true)
        }
    }

    if (knockoutFixtures.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No knockout data available", color = Color.Gray)
        }
        return
    }

    // Grouping into rounds
    val roundsLayout = remember(knockoutFixtures) {
        val groupedByRound = knockoutFixtures.groupBy {
            val rawRound = it.originalData.league?.round.orEmpty()
            when {
                rawRound.contains("Final", ignoreCase = true) && !rawRound.contains("Quarter", ignoreCase = true) && !rawRound.contains("Semi", ignoreCase = true) -> "Final"
                rawRound.contains("Semi", ignoreCase = true) -> "Semi-finals"
                rawRound.contains("Quarter", ignoreCase = true) -> "Quarter-finals"
                rawRound.contains("Round of 16", ignoreCase = true) -> "Round of 16"
                else -> rawRound
            }
        }
        val roundOrder = listOf("Round of 16", "Quarter-finals", "Semi-finals", "Final")
        roundOrder.mapNotNull { roundName ->
            groupedByRound[roundName]?.let { roundName to it }
        }
    }

    // The first round sets the base slot count. All subsequent rounds have fewer slots.
    // Total bracket height = baseSlots * CARD_SLOT_HEIGHT
    val baseSlotCount = roundsLayout.firstOrNull()?.second?.size ?: 1
    val totalBracketHeight = CARD_SLOT_HEIGHT * baseSlotCount + BRACKET_PADDING * 2

    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(vScroll)
            .horizontalScroll(hScroll)
    ) {
        Row(
            modifier = Modifier
                .height(totalBracketHeight)
                .padding(vertical = BRACKET_PADDING, horizontal = 8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top
        ) {
            roundsLayout.forEachIndexed { columnIndex, (roundName, matches) ->
                // Each match in this round occupies (baseSlotCount / matches.size) base slots
                val slotsPerMatch = baseSlotCount / matches.size.coerceAtLeast(1)
                val slotHeight = CARD_SLOT_HEIGHT * slotsPerMatch

                // Round column
                Column(
                    modifier = Modifier
                        .width(COLUMN_WIDTH)
                        .fillMaxHeight()
                ) {
                    // Round header
                    val dateRange = calculateDateRange(matches)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = roundName,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        if (dateRange.isNotEmpty()) {
                            Text(
                                text = dateRange,
                                color = Color.Gray,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    // Match cards — each centred within its slot
                    matches.forEach { match ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(slotHeight),
                            contentAlignment = Alignment.Center
                        ) {
                            KnockoutMatchCard(
                                match = match,
                                cardHeight = CARD_HEIGHT,
                                onClick = { onFixtureClick(match.originalData) }
                            )
                        }
                    }
                }

                // Connector between this round and the next
                if (columnIndex < roundsLayout.size - 1) {
                    val nextMatches = roundsLayout[columnIndex + 1].second
                    BracketConnector(
                        matchCount = matches.size,
                        nextMatchCount = nextMatches.size,
                        slotsPerMatch = slotsPerMatch,
                        baseSlotHeight = CARD_SLOT_HEIGHT,
                        totalHeight = totalBracketHeight - BRACKET_PADDING * 2,
                        connectorWidth = CONNECTOR_WIDTH,
                        cardHeight = CARD_HEIGHT,
                        // Header offset: approximate the header area (round label + date)
                        headerOffset = 48.dp
                    )
                }
            }
        }
    }
}

@Composable
fun BracketConnector(
    matchCount: Int,
    nextMatchCount: Int,
    slotsPerMatch: Int,
    baseSlotHeight: Dp,
    totalHeight: Dp,
    connectorWidth: Dp,
    cardHeight: Dp,
    headerOffset: Dp
) {
    val slotHeightPx = with(androidx.compose.ui.platform.LocalDensity.current) { (baseSlotHeight * slotsPerMatch).toPx() }
    val cardHalfPx = with(androidx.compose.ui.platform.LocalDensity.current) { (cardHeight / 2).toPx() }
    val headerOffsetPx = with(androidx.compose.ui.platform.LocalDensity.current) { headerOffset.toPx() }
    val halfWidthPx = with(androidx.compose.ui.platform.LocalDensity.current) { connectorWidth.toPx() / 2f }

    Canvas(
        modifier = Modifier
            .width(connectorWidth)
            .height(totalHeight)
    ) {
        val strokeWidth = 2.dp.toPx()
        val lineColor = Color.DarkGray

        for (i in 0 until matchCount) {
            // Y-centre of card in this round (within this canvas which has no header by design)
            val cardCentreY = headerOffsetPx + i * slotHeightPx + slotHeightPx / 2f

            // Horizontal stub from card edge to half connector width
            drawLine(
                color = lineColor,
                start = Offset(0f, cardCentreY),
                end = Offset(halfWidthPx, cardCentreY),
                strokeWidth = strokeWidth
            )

            // Every pair of matches connects to one next-round match
            if (i % 2 == 0 && i + 1 < matchCount) {
                val partnerCentreY = headerOffsetPx + (i + 1) * slotHeightPx + slotHeightPx / 2f
                val midY = (cardCentreY + partnerCentreY) / 2f

                // Vertical bar connecting the two pair members
                drawLine(
                    color = lineColor,
                    start = Offset(halfWidthPx, cardCentreY),
                    end = Offset(halfWidthPx, partnerCentreY),
                    strokeWidth = strokeWidth
                )

                // Horizontal stub from midpoint to right edge (next round)
                drawLine(
                    color = lineColor,
                    start = Offset(halfWidthPx, midY),
                    end = Offset(size.width, midY),
                    strokeWidth = strokeWidth
                )
            } else if (matchCount == 1) {
                // Single match (e.g. Final) — just draw a straight line across
                drawLine(
                    color = lineColor,
                    start = Offset(halfWidthPx, cardCentreY),
                    end = Offset(size.width, cardCentreY),
                    strokeWidth = strokeWidth
                )
            }
        }
    }
}

@Composable
fun KnockoutMatchCard(
    match: com.football.model.MatchUiModel,
    cardHeight: Dp = CARD_HEIGHT,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight)
            .background(Color(0xFF282828), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // Status header
        val headerText = when (match.statusShort) {
            "FT", "AET", "PEN" -> "FT"
            "NS", "TBD" -> match.date
            else -> "${match.time}'"
        }
        Text(
            text = headerText,
            color = Color.Gray,
            fontSize = 11.sp
        )

        // Home team row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                SmallTeamIcon(
                    url = match.homeTeamLogo,
                    modifier = Modifier
                        .size(20.dp)
                        .padding(end = 6.dp)
                )
                Text(
                    text = if (match.homeTeamName.isBlank() || match.homeTeamName == "?") "TBD" else match.homeTeamName,
                    color = Color.White,
                    fontSize = 13.sp,
                    maxLines = 1,
                    fontWeight = if (match.homeWinner) FontWeight.Bold else FontWeight.Normal
                )
            }
            Text(
                text = match.homeTeamScore,
                color = if (match.homeWinner) Color.White else Color.Gray,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        // Away team row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                SmallTeamIcon(
                    url = match.awayTeamLogo,
                    modifier = Modifier
                        .size(20.dp)
                        .padding(end = 6.dp)
                )
                Text(
                    text = if (match.awayTeamName.isBlank() || match.awayTeamName == "?") "TBD" else match.awayTeamName,
                    color = Color.White,
                    fontSize = 13.sp,
                    maxLines = 1,
                    fontWeight = if (match.awayWinner) FontWeight.Bold else FontWeight.Normal
                )
            }
            Text(
                text = match.awayTeamScore,
                color = if (match.awayWinner) Color.White else Color.Gray,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

private fun calculateDateRange(matches: List<com.football.model.MatchUiModel>): String {
    if (matches.isEmpty()) return ""
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault())
    val outputSdf = SimpleDateFormat("d MMM", Locale.getDefault())

    val dates = matches.mapNotNull {
        try { sdf.parse(it.originalData.fixture?.date ?: "") } catch (e: Exception) { null }
    }.sorted()

    if (dates.isEmpty()) return ""

    val start = outputSdf.format(dates.first())
    val end = outputSdf.format(dates.last())

    return if (start == end) start else "$start - $end"
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "KnockoutBracket Loading (Light)", showBackground = true)
@Preview(name = "KnockoutBracket Loading (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun LeagueKnockoutBracketLoadingPreview() {
    FootballTheme {
        Surface {
            ShimmerLoading(
                modifier = androidx.compose.ui.Modifier.fillMaxSize()
            )
        }
    }
}
