package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.football.common.extensions.toStringOrEmpty
import com.football.model.FixtureDetail
import com.football.model.navigation.PlayerNav
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.SmallSpace

private typealias MatchStat = FixtureDetail.Response.MatchPlayer.PlayerItem.Statistic

/**
 * Explicit light/dark palette for this sheet, picked from [isSystemInDarkTheme] rather than
 * `MaterialTheme.colorScheme` — this app's own theme has several inverted/misconfigured
 * semantic tokens (`colorScheme.primary` is literally Color.Black in light mode and
 * Color.White in dark mode; `onSurfaceVariant` is White in light mode — see the bottom-nav and
 * jersey-badge fixes earlier this session), so reading those tokens here would silently break
 * on whichever theme wasn't tested. isSystemInDarkTheme() is the same signal MainActivity.kt
 * already uses for edge-to-edge theming, so this stays consistent with how the app decides
 * light vs dark everywhere else, without inheriting the broken color roles.
 */
private data class SheetColors(
    val bg: Color,
    val surface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val divider: Color,
    val toggleSelectedBg: Color
)

@Composable
private fun rememberSheetColors(): SheetColors {
    val dark = isSystemInDarkTheme()
    return remember(dark) {
        if (dark) {
            SheetColors(
                bg = Color(0xFF121212),
                surface = Color(0xFF1E1E1E),
                textPrimary = Color.White,
                textSecondary = Color(0xFFAAAAAA),
                divider = Color(0xFF2E2E2E),
                toggleSelectedBg = Color(0xFF2E2E2E)
            )
        } else {
            SheetColors(
                bg = Color.White,
                surface = Color(0xFFF3F3F3),
                textPrimary = Color(0xFF1A1A1A),
                textSecondary = Color(0xFF6B6B6B),
                divider = Color(0xFFE2E2E2),
                toggleSelectedBg = Color(0xFFECECEC)
            )
        }
    }
}

/**
 * A player picked from either team's lineup (starters + substitutes), lightweight enough for
 * the picker list and the comparison header cards. Built once per sheet open in
 * [buildRoster] rather than re-deriving from the raw lineup shapes at every use site.
 */
private data class ComparablePlayer(
    val id: Int,
    val name: String,
    val photo: String?,
    val position: String?,
    val age: Int?,
    val teamName: String?,
    val teamLogo: String?,
    val rating: String?
)

/** Which of the sheet's three screens is currently showing. */
private sealed interface CompareSheetView {
    data class Single(val playerId: Int) : CompareSheetView
    data class Picking(val forSecondSlot: Boolean, val firstPlayerId: Int?) : CompareSheetView
    data class Comparing(val firstPlayerId: Int, val secondPlayerId: Int) : CompareSheetView
}

/**
 * FotMob-style player bottom sheet: tapping a player on the Lineup pitch opens this showing
 * that player's stats FOR THIS MATCH (joined from [FixtureDetail.Response.players], since the
 * pitch-position model itself only carries a rating + 2 stat counters — see the join helpers
 * below). "Compare" lets the user pick a second player from either team and see stats side by
 * side.
 *
 * No heatmap: API-Football (this app's data source) doesn't provide player touch/positional
 * tracking data anywhere in the response — only FotMob's own proprietary provider does. Building
 * one here would mean fabricating data, which the audit work earlier this session flagged as
 * exactly the kind of thing to avoid (see the "Match Momentum" chart disclosure fix). The stat
 * comparison rows carry the actual value instead.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerCompareBottomSheet(
    fixtureData: FixtureDetail.Response?,
    initialPlayerId: Int,
    onDismiss: () -> Unit,
    onViewProfile: (PlayerNav) -> Unit
) {
    val colors = rememberSheetColors()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var view by remember(initialPlayerId) {
        mutableStateOf<CompareSheetView>(CompareSheetView.Single(initialPlayerId))
    }

    val roster = remember(fixtureData) { buildRoster(fixtureData) }
    val rosterByTeam = remember(roster) { roster.groupBy { it.teamName } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.bg
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            when (val current = view) {
                is CompareSheetView.Single -> {
                    val player = roster.find { it.id == current.playerId }
                    val stat = findMatchStat(fixtureData, current.playerId)
                    SinglePlayerContent(
                        player = player,
                        stat = stat,
                        colors = colors,
                        onCompareClick = {
                            view = CompareSheetView.Picking(
                                forSecondSlot = true,
                                firstPlayerId = current.playerId
                            )
                        },
                        onProfileClick = {
                            player?.let {
                                onViewProfile(
                                    PlayerNav(
                                        id = it.id.toString(),
                                        teamName = it.teamName.toStringOrEmpty(),
                                        name = it.name,
                                        logo = it.photo.toStringOrEmpty()
                                    )
                                )
                            }
                        }
                    )
                }

                is CompareSheetView.Picking -> {
                    val pinnedPlayer = roster.find { it.id == current.firstPlayerId }
                    val pinnedStat = findMatchStat(fixtureData, current.firstPlayerId)
                    PlayerPickerContent(
                        rosterByTeam = rosterByTeam,
                        excludingPlayerId = current.firstPlayerId,
                        pinnedPlayer = pinnedPlayer,
                        pinnedRating = pinnedStat?.games?.rating ?: pinnedPlayer?.rating,
                        colors = colors,
                        onPlayerPicked = { picked ->
                            view = if (current.firstPlayerId != null) {
                                CompareSheetView.Comparing(current.firstPlayerId, picked.id)
                            } else {
                                CompareSheetView.Single(picked.id)
                            }
                        },
                        onCancel = {
                            // Cancel always resolves back to a single-player view of whichever
                            // player was pinned when the picker opened — simple and predictable,
                            // even though it means cancelling out of a "change player" swap
                            // doesn't restore the exact prior 2-player comparison.
                            view = if (current.firstPlayerId != null) {
                                CompareSheetView.Single(current.firstPlayerId)
                            } else {
                                view
                            }
                        }
                    )
                }

                is CompareSheetView.Comparing -> {
                    val playerA = roster.find { it.id == current.firstPlayerId }
                    val playerB = roster.find { it.id == current.secondPlayerId }
                    val statA = findMatchStat(fixtureData, current.firstPlayerId)
                    val statB = findMatchStat(fixtureData, current.secondPlayerId)
                    ComparisonContent(
                        playerA = playerA,
                        playerB = playerB,
                        statA = statA,
                        statB = statB,
                        colors = colors,
                        onChangePlayerA = {
                            view = CompareSheetView.Picking(
                                forSecondSlot = false,
                                firstPlayerId = current.secondPlayerId
                            )
                        },
                        onChangePlayerB = {
                            view = CompareSheetView.Picking(
                                forSecondSlot = true,
                                firstPlayerId = current.firstPlayerId
                            )
                        }
                    )
                }
            }
        }
    }
}

// ==========================================
// SINGLE PLAYER CARD
// ==========================================

@Composable
private fun SinglePlayerContent(
    player: ComparablePlayer?,
    stat: MatchStat?,
    colors: SheetColors,
    onCompareClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Only the header/stats scroll — the Profile/Compare row sits outside this weighted,
        // scrollable block so it stays pinned as a fixed footer instead of trailing off the
        // bottom of a long stat list (e.g. a 13-row outfield player) like it did before.
        // fill = false caps this at the available space instead of forcing it to consume all of
        // it — with fill = true (the default) the sheet always stretched to near-full screen
        // height even for a short goalkeeper's stat list; this lets the sheet wrap to its actual
        // content height and only grow to fill/scroll when content genuinely overflows.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
        ) {
            PlayerHeaderCard(
                player = player,
                rating = stat?.games?.rating ?: player?.rating,
                colors = colors
            )
            MinSpace()
            InfoRow(player = player, colors = colors)
            SmallSpace()
            HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = "TOP STATS",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = colors.textPrimary,
                modifier = Modifier.fillMaxWidth()
            )
            SmallSpace()
            val rows = statRowsFor(player?.position)
            rows.forEach { row ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = row.label, fontSize = 14.sp, color = colors.textSecondary)
                    Text(
                        text = row.display(stat),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.textPrimary
                    )
                }
            }
        }
        // Footer sits in its own solid-background box so the buttons read as an anchored bottom
        // bar rather than floating loosely wherever the scrollable list happens to end.
        Box(
            Modifier
                .fillMaxWidth()
                .background(colors.bg)
                .padding(top = 8.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                PillButton(text = "Profile", colors = colors, onClick = onProfileClick)
                SmallSpace()
                PillButton(text = "Compare", colors = colors, onClick = onCompareClick)
            }
        }
    }
}

@Composable
private fun PillButton(
    text: String,
    colors: SheetColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(50), clip = false)
            .clip(RoundedCornerShape(50))
            .background(colors.bg)
            .border(1.dp, colors.divider, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = colors.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun PlayerHeaderCard(player: ComparablePlayer?, rating: String?, colors: SheetColors) {
    Box(contentAlignment = Alignment.Center) {
        FootImage(
            url = player?.photo.toStringOrEmpty(),
            contentDescription = player?.name.toStringOrEmpty(),
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(colors.surface)
        )
        if (!rating.isNullOrBlank() && rating != "0" && rating != "0.0") {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(ratingColorFor(rating))
                    .border(2.dp, colors.bg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = rating,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
    SmallSpace()
    Text(
        text = player?.name.toStringOrEmpty(),
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        color = colors.textPrimary
    )
    if (!player?.teamName.isNullOrBlank()) {
        Text(
            text = player?.teamName.toStringOrEmpty(),
            fontSize = 13.sp,
            color = colors.textSecondary
        )
    }
}

/**
 * Position / Age strip beneath the player's name. No Country column: the model's `country`
 * field on this pitch-position player shape is deliberately repurposed by
 * MatchUseCase.kt:715 (`country = team?.logo`) to carry the team logo URL, not an actual
 * country — API-Football's lineup response doesn't include per-player nationality here at all
 * (see [PlayerCompareBottomSheet]'s no-heatmap note for the same "don't display data we don't
 * actually have" reasoning).
 */
@Composable
private fun InfoRow(player: ComparablePlayer?, colors: SheetColors) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        InfoColumn(
            value = player?.position.toStringOrEmpty().ifBlank { "-" },
            label = "Position",
            colors = colors
        )
        if (player?.age != null && player.age > 0) {
            InfoColumn(value = player.age.toString(), label = "Age", colors = colors)
        }
    }
}

@Composable
private fun InfoColumn(value: String, label: String, colors: SheetColors) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = colors.textPrimary
        )
        Text(text = label, fontSize = 11.sp, color = colors.textSecondary)
    }
}

// ==========================================
// PLAYER PICKER — FotMob-style team-crest toggle + single-team roster below
// ==========================================

@Composable
private fun PlayerPickerContent(
    rosterByTeam: Map<String?, List<ComparablePlayer>>,
    excludingPlayerId: Int?,
    pinnedPlayer: ComparablePlayer?,
    pinnedRating: String?,
    colors: SheetColors,
    onPlayerPicked: (ComparablePlayer) -> Unit,
    onCancel: () -> Unit
) {
    val teams = remember(rosterByTeam) { rosterByTeam.keys.toList() }
    var selectedTeam by remember(teams) { mutableStateOf(teams.firstOrNull()) }

    Column(Modifier.fillMaxWidth()) {
        // Same two-card header the comparison screen uses — the already-picked player stays
        // pinned on the left, an empty placeholder on the right shows what's about to be filled,
        // so picking a player reads as completing this row rather than a context switch.
        Row(Modifier.fillMaxWidth()) {
            MiniPlayerCard(
                player = pinnedPlayer,
                rating = pinnedRating,
                colors = colors,
                onClick = {},
                modifier = Modifier.weight(1f)
            )
            SmallSpace()
            EmptyPlayerCardPlaceholder(colors = colors, modifier = Modifier.weight(1f))
        }
        MinSpace()
        HorizontalDivider(color = colors.divider)
        SmallSpace()
        Text(
            text = "Select player",
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = colors.textPrimary
        )
        SmallSpace()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            teams.forEach { team ->
                TeamToggle(
                    teamName = team,
                    logo = rosterByTeam[team]?.firstOrNull()?.teamLogo,
                    selected = team == selectedTeam,
                    colors = colors,
                    onClick = { selectedTeam = team },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        SmallSpace()
        HorizontalDivider(color = colors.divider)
        LazyColumn(Modifier.heightIn(max = 420.dp)) {
            items(
                rosterByTeam[selectedTeam].orEmpty()
                    .filter { it.id != excludingPlayerId }) { player ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onPlayerPicked(player) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FootImage(
                        url = player.photo.toStringOrEmpty(),
                        contentDescription = player.name,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                    )
                    SmallSpace()
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = player.name,
                            fontSize = 14.sp,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!player.position.isNullOrBlank()) {
                            Text(
                                text = player.position.toStringOrEmpty(),
                                fontSize = 11.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                    if (!player.rating.isNullOrBlank() && player.rating != "0" && player.rating != "0.0") {
                        RatingPill(rating = player.rating)
                    }
                }
            }
        }
        MinSpace()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            PillButton(text = "Cancel", colors = colors, onClick = onCancel)
        }
        SmallSpace()
    }
}

/** The not-yet-picked slot in the picker's header row — an outlined circle + two placeholder
 * bars, matching the reference design's empty second card. */
@Composable
private fun EmptyPlayerCardPlaceholder(colors: SheetColors, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, colors.divider, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(colors.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.SwapHoriz,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
        SmallSpace()
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(colors.surface)
        )
        SmallSpace()
        Box(
            Modifier
                .fillMaxWidth(0.6f)
                .height(10.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(colors.surface)
        )
    }
}

@Composable
private fun TeamToggle(
    teamName: String?,
    logo: String?,
    selected: Boolean,
    colors: SheetColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) colors.toggleSelectedBg else Color.Transparent)
            .border(
                1.dp,
                if (selected) colors.textPrimary else colors.divider,
                RoundedCornerShape(50)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FootImage(
            url = logo.toStringOrEmpty(),
            contentDescription = teamName.toStringOrEmpty(),
            modifier = Modifier.size(22.dp)
        )
        SmallSpace()
        Text(
            text = teamName.toStringOrEmpty(),
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) colors.textPrimary else colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ==========================================
// COMPARISON VIEW
// ==========================================

@Composable
private fun ComparisonContent(
    playerA: ComparablePlayer?,
    playerB: ComparablePlayer?,
    statA: MatchStat?,
    statB: MatchStat?,
    colors: SheetColors,
    onChangePlayerA: () -> Unit,
    onChangePlayerB: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            MiniPlayerCard(
                player = playerA,
                rating = statA?.games?.rating ?: playerA?.rating,
                colors = colors,
                onClick = onChangePlayerA,
                modifier = Modifier.weight(1f)
            )
            SmallSpace()
            MiniPlayerCard(
                player = playerB,
                rating = statB?.games?.rating ?: playerB?.rating,
                colors = colors,
                onClick = onChangePlayerB,
                modifier = Modifier.weight(1f)
            )
        }
        MinSpace()
        HorizontalDivider(color = colors.divider)
        SmallSpace()
        // Whichever player has richer position data (outfield usually has more populated stat
        // categories than a GK) decides which rows are shown, so a GK-vs-outfield comparison
        // doesn't collapse to only the handful of stats both positions share.
        val rows = statRowsFor(playerA?.position ?: playerB?.position)
        LazyColumn(Modifier.heightIn(max = 420.dp)) {
            items(rows) { row ->
                CompareStatRow(row = row, statA = statA, statB = statB, colors = colors)
            }
        }
    }
}

@Composable
private fun MiniPlayerCard(
    player: ComparablePlayer?,
    rating: String?,
    colors: SheetColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surface)
            .clickable { onClick() }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            FootImage(
                url = player?.photo.toStringOrEmpty(),
                contentDescription = player?.name.toStringOrEmpty(),
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.bg)
            )
            if (!rating.isNullOrBlank() && rating != "0" && rating != "0.0") {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(ratingColorFor(rating))
                        .border(2.dp, colors.surface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = rating,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
        SmallSpace()
        Text(
            text = player?.name.toStringOrEmpty(),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        if (!player?.position.isNullOrBlank()) {
            Text(
                text = player?.position.toStringOrEmpty(),
                fontSize = 11.sp,
                color = colors.textSecondary
            )
        }
        Icon(
            Icons.Filled.SwapHoriz,
            contentDescription = "Change player",
            modifier = Modifier
                .size(18.dp)
                .padding(top = 2.dp),
            tint = colors.textSecondary
        )
    }
}

@Composable
private fun RatingPill(rating: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(ratingColorFor(rating)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = rating,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun CompareStatRow(
    row: CompareStat,
    statA: MatchStat?,
    statB: MatchStat?,
    colors: SheetColors
) {
    val valueA = row.numericValue(statA)
    val valueB = row.numericValue(statB)
    val aWins = row.higherIsBetter != null && valueA != valueB &&
            (if (row.higherIsBetter) valueA > valueB else valueA < valueB)
    val bWins = row.higherIsBetter != null && valueA != valueB &&
            (if (row.higherIsBetter) valueB > valueA else valueB < valueA)

    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(0.3f), contentAlignment = Alignment.Center) {
            StatValue(text = row.display(statA), highlighted = aWins, colors = colors)
        }
        Text(
            text = row.label,
            modifier = Modifier.weight(0.4f),
            textAlign = TextAlign.Center,
            fontSize = 12.sp,
            color = colors.textSecondary
        )
        Box(modifier = Modifier.weight(0.3f), contentAlignment = Alignment.Center) {
            StatValue(text = row.display(statB), highlighted = bWins, colors = colors)
        }
    }
}

/** A winning value renders as a solid rounded pill (matching the reference design); a
 * non-winning or neutral value is plain text. */
@Composable
private fun StatValue(text: String, highlighted: Boolean, colors: SheetColors) {
    if (highlighted) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(greenColor)
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text(text = text, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    } else {
        Text(
            text = text,
            color = colors.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal
        )
    }
}

// ==========================================
// STAT ROW DEFINITIONS
// ==========================================

private data class CompareStat(
    val label: String,
    val display: (MatchStat?) -> String,
    val numericValue: (MatchStat?) -> Double,
    /** null = purely informational, no highlight (e.g. cards, fouls). */
    val higherIsBetter: Boolean?
)

private fun statRowsFor(position: String?): List<CompareStat> {
    val isGoalkeeper = position?.startsWith("G", ignoreCase = true) == true
    val common = listOf(
        CompareStat(
            "Rating",
            { it?.games?.rating.orDash() },
            { it?.games?.rating?.toDoubleOrNull() ?: 0.0 },
            true
        ),
        CompareStat(
            "Minutes",
            { it?.games?.minutes.orZero() },
            { (it?.games?.minutes ?: 0).toDouble() },
            true
        ),
    )
    val goalkeeperOnly = listOf(
        CompareStat(
            "Saves",
            { it?.goals?.saves.orZero() },
            { (it?.goals?.saves ?: 0).toDouble() },
            true
        ),
        CompareStat(
            "Goals conceded",
            { it?.goals?.conceded.orZero() },
            { (it?.goals?.conceded ?: 0).toDouble() },
            false
        ),
    )
    val outfieldOnly = listOf(
        CompareStat(
            "Goals",
            { it?.goals?.total.orZero() },
            { (it?.goals?.total ?: 0).toDouble() },
            true
        ),
        CompareStat(
            "Assists",
            { it?.goals?.assists.orZero() },
            { (it?.goals?.assists ?: 0).toDouble() },
            true
        ),
        CompareStat(
            "Shots on target",
            { it?.shots?.on.orZero() },
            { (it?.shots?.on ?: 0).toDouble() },
            true
        ),
        CompareStat(
            "Total shots",
            { it?.shots?.total.orZero() },
            { (it?.shots?.total ?: 0).toDouble() },
            true
        ),
        CompareStat(
            "Dribbles success",
            { it?.dribbles?.success.orZero() },
            { (it?.dribbles?.success ?: 0).toDouble() },
            true
        ),
        CompareStat(
            "Tackles",
            { it?.tackles?.total.orZero() },
            { (it?.tackles?.total ?: 0).toDouble() },
            true
        ),
        CompareStat(
            "Duels won",
            { "${it?.duels?.won.orZero()}/${it?.duels?.total.orZero()}" },
            { (it?.duels?.won ?: 0).toDouble() },
            true
        ),
    )
    val closing = listOf(
        CompareStat(
            "Pass accuracy",
            { (it?.passes?.accuracy.takeUnless { acc -> acc.isNullOrBlank() }?.plus("%")) ?: "-" },
            { it?.passes?.accuracy?.toDoubleOrNull() ?: 0.0 },
            true
        ),
        CompareStat(
            "Key passes",
            { it?.passes?.key.orZero() },
            { (it?.passes?.key ?: 0).toDouble() },
            true
        ),
        CompareStat(
            "Fouls committed",
            { it?.fouls?.committed.orZero() },
            { (it?.fouls?.committed ?: 0).toDouble() },
            null
        ),
        CompareStat(
            "Cards",
            { statCards(it) },
            { ((it?.cards?.yellow ?: 0) + (it?.cards?.red ?: 0)).toDouble() },
            null
        ),
    )
    return common + (if (isGoalkeeper) goalkeeperOnly else outfieldOnly) + closing
}

private fun statCards(stat: MatchStat?): String {
    val yellow = stat?.cards?.yellow ?: 0
    val red = stat?.cards?.red ?: 0
    if (yellow == 0 && red == 0) return "-"
    return buildString {
        if (yellow > 0) append("🟨$yellow ")
        if (red > 0) append("🟥$red")
    }.trim()
}

private fun Int?.orZero(): String = (this ?: 0).toString()
private fun String?.orDash(): String = this?.takeIf { it.isNotBlank() } ?: "-"

private fun ratingColorFor(rating: String?): Color {
    val value = rating?.toDoubleOrNull() ?: 0.0
    return when {
        value >= 7.5 -> Color(0xFF4CAF50)
        value >= 6.5 -> Color(0xFFFFA000)
        value > 0.0 -> Color(0xFFF44336)
        else -> Color.Gray
    }
}

// ==========================================
// DATA JOIN HELPERS
// ==========================================

/**
 * [FixtureDetail.Response.Lineup.StartXI.Player]/[FixtureDetail.Response.Lineup.Substitute.Player]
 * only carry a rating string plus two ad hoc counters (goals/defended) — the full per-match
 * breakdown (passes, tackles, duels, shots, ...) lives in a separate, un-joined list:
 * [FixtureDetail.Response.players]. This walks that list to find one player's stat block.
 */
private fun findMatchStat(fixtureData: FixtureDetail.Response?, playerId: Int?): MatchStat? {
    if (playerId == null) return null
    fixtureData?.players?.forEach { matchPlayer ->
        matchPlayer?.players?.forEach { item ->
            if (item?.player?.id == playerId) {
                return item.statistics?.firstOrNull()
            }
        }
    }
    return null
}

private fun buildRoster(fixtureData: FixtureDetail.Response?): List<ComparablePlayer> {
    val result = mutableListOf<ComparablePlayer>()
    fixtureData?.lineups?.forEach { lineup ->
        val teamName = lineup?.team?.name
        val teamLogo = lineup?.team?.logo
        lineup?.startXI?.forEach { entry ->
            val player = entry?.player
            val id = player?.id
            if (id != null) {
                result += ComparablePlayer(
                    id = id,
                    name = player.name.toStringOrEmpty(),
                    photo = player.photo,
                    position = player.pos,
                    age = player.age,
                    teamName = teamName,
                    teamLogo = teamLogo,
                    rating = player.rating
                )
            }
        }
        lineup?.substitutes?.forEach { entry ->
            val player = entry?.player
            val id = player?.id
            if (id != null && result.none { it.id == id }) {
                result += ComparablePlayer(
                    id = id,
                    name = player.name.toStringOrEmpty(),
                    photo = player.photo,
                    position = player.pos,
                    age = null,
                    teamName = teamName,
                    teamLogo = teamLogo,
                    rating = null
                )
            }
        }
    }
    return result
}
