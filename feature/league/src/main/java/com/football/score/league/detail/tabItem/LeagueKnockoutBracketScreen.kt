package com.football.score.league.detail.tabItem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.extensions.toKnockoutDisplayDate
import com.football.common.extensions.toKnockoutDisplayTime
import com.football.common.extensions.toStringOrEmpty
import com.football.model.Fixtures
import com.football.score.league.detail.LeagueDetailViewModel
import designsystem.F11Card
import designsystem.component.ShimmerLoading
import designsystem.component.SmallTeamIcon
import designsystem.theme.FootballTheme
import kotlinx.coroutines.launch

/** Height of one base match slot. All geometry derives from this. */
private val CARD_SLOT_HEIGHT: Dp = 134.dp

/** Width of each round column (match card area). */
private val COLUMN_WIDTH: Dp = 280.dp

/** Gap between rounds in the pager. */
private val PAGE_SPACING: Dp = 16.dp

/** Vertical padding top/bottom. */
private val BRACKET_PADDING: Dp = 16.dp

/** Card height (must be < CARD_SLOT_HEIGHT). */
private val CARD_HEIGHT: Dp = 110.dp

@Composable
fun LeagueKnockoutBracketScreen(
    viewModel: LeagueDetailViewModel = hiltViewModel(),
    onFixtureClick: (Fixtures.Response) -> Unit = {}
) {
    val fixturesResult by viewModel.knockoutBracketState.collectAsStateWithLifecycle()
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle<Int?>(null)
    val season = selectedYear.toStringOrEmpty()

    LaunchedEffect(season) {
        if (season.isNotEmpty()) {
            viewModel.loadKnockoutBracket(leagueId = viewModel.leagueId, season = season)
        }
    }

    if (fixturesResult is com.football.common.result.Result.Loading) {
        ShimmerLoading(modifier = Modifier.fillMaxSize())
        return
    }

    val finalRoundsLayout =
        (fixturesResult as? com.football.common.result.Result.Success)?.data ?: emptyList()

    if (finalRoundsLayout.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No knockout data available", color = Color.Gray)
        }
        return
    }

    val pagerState = androidx.compose.foundation.pager.rememberPagerState { finalRoundsLayout.size }
    val coroutineScope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        // Tab-like Round selections (Synchronized with Pager)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(finalRoundsLayout) { index, roundPair ->
                RoundChip(
                    text = roundPair.first,
                    isSelected = pagerState.currentPage == index,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    }
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 40.dp),
            pageSpacing = PAGE_SPACING,
            beyondViewportPageCount = 2,
            verticalAlignment = Alignment.Top
        ) { pageIndex ->
            val roundPair = finalRoundsLayout[pageIndex]
            val roundName = roundPair.first
            val roundMatches = roundPair.second

            val isWinnerRound = roundName.lowercase().contains("winner")
            val isFinal = (roundName.lowercase().contains("final") && !roundName.lowercase()
                .contains("quarter") && !roundName.lowercase().contains("semi")) || isWinnerRound

            val firstSingleRoundIndex =
                finalRoundsLayout.indexOfFirst { it.second.size == 1 }.takeIf { it != -1 }
                    ?: (finalRoundsLayout.size - 1)

            // Focus Factor calculation (compatible with older Compose versions)
            val pageOffsetFraction = pagerState.currentPageOffsetFraction
            val distance = kotlin.math.abs(pagerState.currentPage - pageIndex + pageOffsetFraction)
            val focusFactor = (1.0f - (distance * 0.4f)).coerceIn(0.6f, 1.0f)

            // Step logic remains but is throttled by focusFactor to "collapse" unfocused rounds
            val step = 1 shl pageIndex.coerceAtMost(firstSingleRoundIndex)
            val animatedSlotHeight = CARD_SLOT_HEIGHT * step * focusFactor

            Column(
                modifier = Modifier
                    .width(COLUMN_WIDTH)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val currentCardHeight =
                    if (isFinal || isWinnerRound) CARD_HEIGHT * 1.5f else CARD_HEIGHT
                val initialOffset = (animatedSlotHeight / 2) - (currentCardHeight / 2)

                Spacer(modifier = Modifier.height(initialOffset))

                roundMatches.forEachIndexed { matchIndex, matchPair ->
                    val match = matchPair.first
                    val stableMatch =
                        match?.let { com.football.ui.stability.StableMatchUiModel(it) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(currentCardHeight)
                    ) {
                        // Drawing connectors from WITHIN the page to stay precisely aligned
                        if (pageIndex < finalRoundsLayout.size - 1) {
                            val nextDistance =
                                kotlin.math.abs(pagerState.currentPage - (pageIndex + 1) + pageOffsetFraction)
                            val nextFocusFactor =
                                (1.0f - (nextDistance * 0.4f)).coerceIn(0.6f, 1.0f)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .drawConnectorLinesOnPage(
                                        isUpper = matchIndex % 2 == 0,
                                        isSingle = roundMatches.size == 1,
                                        focusFactor = focusFactor,
                                        nextFocusFactor = nextFocusFactor,
                                        step = step,
                                        totalHeight = currentCardHeight
                                    )
                            )
                        }

                        if (isWinnerRound) {
                            KnockoutWinnerCard(match = stableMatch, cardHeight = currentCardHeight)
                        } else if (roundName == "Final") {
                            KnockoutFinalCard(
                                match = stableMatch,
                                onClick = { match?.let { onFixtureClick(it.originalData) } }
                            )
                        } else {
                            KnockoutMatchCard(
                                match = stableMatch,
                                onClick = { match?.let { onFixtureClick(it.originalData) } }
                            )
                        }
                    }

                    if (matchIndex < roundMatches.size - 1) {
                        Spacer(modifier = Modifier.height(animatedSlotHeight - currentCardHeight))
                    }
                }
            }
        }
    }
}

private fun Modifier.drawConnectorLinesOnPage(
    isUpper: Boolean,
    isSingle: Boolean,
    focusFactor: Float,
    nextFocusFactor: Float,
    step: Int,
    totalHeight: androidx.compose.ui.unit.Dp
): Modifier = this.drawBehind {
    val color = Color(0xFF3F51B5).copy(alpha = 0.6f)
    val strokeWidth = 1.5.dp.toPx()
    val w = size.width
    val h = size.height

    val slotPx = CARD_SLOT_HEIGHT.toPx() * step * focusFactor

    // Start point is middle-right of current card
    val startX = w
    val startY = h / 2

    // Gap in Pager coordinate space (page gap + spacing to touch the next card center)
    val endX = w + 42.dp.toPx()

    if (isSingle) {
        drawLine(
            color,
            start = androidx.compose.ui.geometry.Offset(startX, startY),
            end = androidx.compose.ui.geometry.Offset(endX, startY),
            strokeWidth = strokeWidth
        )
    } else {
        val midX = startX + 12.dp.toPx()
        val nextCenterY = if (isUpper) startY + (slotPx / 2) else startY - (slotPx / 2)

        drawLine(
            color,
            start = androidx.compose.ui.geometry.Offset(startX, startY),
            end = androidx.compose.ui.geometry.Offset(midX, startY),
            strokeWidth = strokeWidth
        )
        drawLine(
            color,
            start = androidx.compose.ui.geometry.Offset(midX, startY),
            end = androidx.compose.ui.geometry.Offset(midX, nextCenterY),
            strokeWidth = strokeWidth
        )
        drawLine(
            color,
            start = androidx.compose.ui.geometry.Offset(midX, nextCenterY),
            end = androidx.compose.ui.geometry.Offset(endX, nextCenterY),
            strokeWidth = strokeWidth
        )
    }
}

// Replaced by drawConnectorLinesOnPage for dynamic scaling

@Composable
fun RoundChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.height(38.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun KnockoutFinalCard(
    match: com.football.ui.stability.StableMatchUiModel?,
    onClick: () -> Unit
) {
    val match = match?.value
    androidx.compose.material3.Surface(
        modifier = Modifier
            .width(COLUMN_WIDTH)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    TeamResultRowCompact(
                        logo = match?.homeTeamLogo ?: "",
                        name = match?.homeTeamName ?: "TBD",
                        isWinner = match?.homeWinner ?: false
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    TeamResultRowCompact(
                        logo = match?.awayTeamLogo ?: "",
                        name = match?.awayTeamName ?: "TBD",
                        isWinner = match?.awayWinner ?: false
                    )
                }

                // Trophy and Result
                Column(
                    modifier = Modifier.padding(start = 16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (match?.statusShort == "FT" || match?.statusShort == "AET" || match?.statusShort == "PEN") {
                        Text(
                            text = "${match.homeTeamScore} - ${match.awayTeamScore}",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                    } else {
                        Text(
                            text = match?.originalData?.fixture?.date?.toKnockoutDisplayDate()
                                ?: "TBD",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Venue Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = match?.originalData?.fixture?.venue?.name ?: "TBD",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
                Text(
                    text = match?.originalData?.fixture?.venue?.city ?: "",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

// FinalTeamSlot removed and replaced by TeamResultRowCompact

@Composable
fun KnockoutMatchCard(
    match: com.football.ui.stability.StableMatchUiModel?,
    onClick: () -> Unit
) {
    val match = match?.value
    androidx.compose.material3.Surface(
        modifier = Modifier
            .width(COLUMN_WIDTH)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Team names on the left
                TeamResultRowCompact(
                    logo = match?.homeTeamLogo ?: "",
                    name = match?.homeTeamName ?: "TBD",
                    isWinner = match?.homeWinner ?: false
                )
                Spacer(modifier = Modifier.height(10.dp))
                TeamResultRowCompact(
                    logo = match?.awayTeamLogo ?: "",
                    name = match?.awayTeamName ?: "TBD",
                    isWinner = match?.awayWinner ?: false
                )
            }

            // Divider and Match Info on the right
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(40.dp)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
            )

            Column(
                modifier = Modifier
                    .padding(start = 12.dp),
                horizontalAlignment = Alignment.End
            ) {
                if (match?.statusShort == "FT" || match?.statusShort == "AET" || match?.statusShort == "PEN") {
                    Text(
                        text = "${match.homeTeamScore} - ${match.awayTeamScore}",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = match.statusShort,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = match?.originalData?.fixture?.date?.toKnockoutDisplayDate() ?: "-",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = match?.originalData?.fixture?.date?.toKnockoutDisplayTime() ?: "",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamResultRowCompact(
    logo: String,
    name: String,
    isWinner: Boolean
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SmallTeamIcon(url = logo, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = name,
            color = if (isWinner) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
    }
}

// TeamResultRow replaced by TeamResultRowCompact

@Composable
fun KnockoutWinnerCard(
    match: com.football.ui.stability.StableMatchUiModel?,
    cardHeight: androidx.compose.ui.unit.Dp = CARD_HEIGHT
) {
    val match = match?.value
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = Color(0xFFFFD700),
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "CHAMPIONS",
                color = Color(0xFFFFD700),
                fontSize = 14.sp,
                fontWeight = FontWeight.Black
            )

            val winnerName =
                if (match?.homeWinner == true) match.homeTeamName else if (match?.awayWinner == true) match.awayTeamName else "TBD"
            val winnerLogo =
                if (match?.homeWinner == true) match.homeTeamLogo else if (match?.awayWinner == true) match.awayTeamLogo else ""

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                SmallTeamIcon(url = winnerLogo, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = winnerName,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
            }
        }
    }
}


// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "KnockoutBracket Loading (Light)", showBackground = true)
@Preview(
    name = "KnockoutBracket Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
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
