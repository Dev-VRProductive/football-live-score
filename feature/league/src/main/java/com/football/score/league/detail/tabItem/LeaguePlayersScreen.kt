package com.football.score.league.detail.tabItem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.model.Player
import com.football.model.PlayerStatistics
import com.football.model.navigation.PlayerNav
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.BaseLayout
import designsystem.component.FootImage
import designsystem.component.SmallTeamIcon
import designsystem.component.debounceClick
import designsystem.theme.FootballTheme
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun LeaguePlayersScreen(
    modifier: Modifier = Modifier,
    onPlayerClick: (PlayerNav) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {

    LaunchedEffect(Unit) {
        viewModel.logEvent(AnalyticsEvent.TabName.PLAYERS)
    }

    BaseLayout {
        LeaguePlayersListing(
            onPlayerClick = onPlayerClick,
            leagueId = viewModel.leagueId
        )

    }
}

@Composable
fun LeaguePlayersListing(
    modifier: Modifier = Modifier,
    leagueId: String,
    onPlayerClick: (PlayerNav) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel(),

    ) {
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val season = selectedYear.toStringOrEmpty()
    val tabColor by viewModel.tabColor.collectAsStateWithLifecycle(0xFF4CAF50)

    if (season.isNotEmpty()) {
        val playersFlow = remember(leagueId, season) {
            viewModel.getLeaguePlayers(
                leagueId = leagueId.toIntOrNull(),
                season = season.toIntOrNull()
            )
        }
        val lazyPagingItems = playersFlow.collectAsLazyPagingItems()

        LazyColumn(Modifier.fillMaxSize()) {
            items(
                count = lazyPagingItems.itemCount,
                key = { index -> lazyPagingItems[index]?.player?.id ?: index },
                contentType = { "LeaguePlayerItem" }
            ) { index ->
                val item = lazyPagingItems[index]
                item?.let {
                    LeaguePlayerItem(
                        players = item,
                        onPlayerClick = onPlayerClick,
                        tabColorCode = tabColor
                    )
                }
            }

            when (lazyPagingItems.loadState.refresh) {
                is LoadState.Loading -> {

                    item { ShowLoading(Modifier.fillParentMaxSize()) }
                }

                is LoadState.Error -> {
                    item {
                        NoPlayersFound(Modifier.fillParentMaxSize())
                    }
                }

                is LoadState.NotLoading -> {
                    if (lazyPagingItems.itemCount == 0) {
                        item { NoPlayersFound(Modifier.fillParentMaxSize()) }
                    }
                }
            }

            when (lazyPagingItems.loadState.append) {
                is LoadState.Loading -> {
                    item {
                        ShowLoading(Modifier.fillParentMaxSize())
                    }
                }

                is LoadState.Error -> {
                    item {
                        NoPlayersFound(Modifier.fillParentMaxSize())
                    }
                }

                else -> {

                }
            }
        }
    } else {
        ShowLoading()
    }

}

@Composable
fun ShowLoading(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
    }
}

@Composable
private fun NoPlayersFound(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        ItemError(
            type = stringResource(R.string.league),
            item = stringResource(R.string.players)
        )

    }
}

@Composable
fun LeaguePlayerItem(
    modifier: Modifier = Modifier,
    players: PlayerStatistics.Response?,
    onPlayerClick: ((PlayerNav) -> Unit)? = null,
    tabColorCode: Long = 0xFF4CAF50L
) {
    val tabColorVal = remember(tabColorCode) { Color(tabColorCode.or(0xFF000000)) }
    val player = players?.player
    val statistic = players?.statistics?.firstOrNull()
    val jerseyNumberVal = remember(players) {
        val num = players?.statistics?.firstNotNullOfOrNull { it?.games?.number } ?: player?.number
        if (num != null && num > 0) num else null
    }
    val ratingString = statistic?.games?.rating ?: ""
    val ratingValue = remember(ratingString) { ratingString.toDoubleOrNull() ?: 0.0 }
    val formattedRating = remember(ratingString) { formatRating(ratingString) }
    val ratingColor = remember(ratingValue) { ratingColorFor(ratingValue) }

    val positionLabel = remember(statistic?.games?.position) {
        when (statistic?.games?.position?.lowercase()) {
            "goalkeeper" -> "Goalkeeper"
            "defender" -> "Defender"
            "midfielder" -> "Midfielder"
            "attacker" -> "Attacker"
            "forward" -> "Forward"
            else -> statistic?.games?.position.toStringOrEmpty()
        }
    }

    F11Card(
        modifier = modifier
            .padding(horizontal = 14.dp, vertical = 5.dp)
            .fillMaxWidth()
            .debounceClick {
                player?.let {
                    onPlayerClick?.invoke(
                        PlayerNav(
                            id = it.id.toStringOrEmpty(),
                            teamName = statistic?.team?.name.toStringOrEmpty(),
                            logo = it.photo.toStringOrEmpty(),
                            name = it.name.toStringOrEmpty(),
                            colorCode = tabColorCode
                        )
                    )
                }
            }
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Player Profile Image Section
            Box(
                modifier = Modifier.size(58.dp),
                contentAlignment = Alignment.Center
            ) {
                FootImage(
                    url = player?.photo.toStringOrEmpty(),
                    contentDescription = "Photo",
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), CircleShape)
                )

                if (jerseyNumberVal != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(tabColorVal)
                            .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = jerseyNumberVal.toStringOrEmpty(),
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (player?.injured == true) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, Color.Red.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            modifier = Modifier.size(12.dp),
                            tint = Color.Red,
                            contentDescription = "Injured"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Information Center Section
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player?.name.toStringOrEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (positionLabel.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = positionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    SmallTeamIcon(
                        url = statistic?.team?.logo.toStringOrEmpty(),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = statistic?.team?.name.toStringOrEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Rating Section (Right-aligned)
            if (formattedRating.isNotEmpty()) {
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Rating",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        letterSpacing = 0.2.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    PlayerRatingBadge(
                        rating = formattedRating,
                        ratingColor = ratingColor
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerRatingBadge(
    rating: String,
    ratingColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = ratingColor,
                shape = RoundedCornerShape(6.dp)
            )
            .border(
                width = 0.5.dp,
                color = Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = rating,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            letterSpacing = 0.2.sp,
            lineHeight = 14.sp
        )
    }
}

/**
 * Format player rating ensuring at most 2 decimal places (e.g. 7.2, 7.35, 6.96),
 * trimming redundant trailing zeroes beyond 1 decimal place.
 */
private fun formatRating(rating: String?): String {
    if (rating.isNullOrBlank() || rating == "null" || rating == "-") return ""
    val value = rating.toDoubleOrNull() ?: return ""
    if (value <= 0.0) return ""
    val df = DecimalFormat("#0.0#", DecimalFormatSymbols(Locale.US))
    return df.format(value)
}

/**
 * Dynamic rating color matching football analytics standards (Sofascore / FotMob):
 * >= 8.0: Exceptional (Blue)
 * >= 7.0: Good (Green)
 * >= 6.5: Average (Amber)
 * >= 6.0: Below Average (Orange)
 * < 6.0:  Low (Red)
 */
private fun ratingColorFor(value: Double): Color = when {
    value >= 8.0 -> Color(0xFF3B82F6) // Blue - Exceptional
    value >= 7.0 -> Color(0xFF22C55E) // Green - Good
    value >= 6.5 -> Color(0xFFF59E0B) // Amber - Average
    value >= 6.0 -> Color(0xFFF97316) // Orange - Below Average
    value > 0.0 -> Color(0xFFEF4444)  // Red - Poor
    else -> Color(0xFF757575)
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "LeaguePlayers Loading (Light)", showBackground = true)
@Preview(
    name = "LeaguePlayers Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun LeaguePlayersLoadingPreview() {
    FootballTheme {
        Surface {
            ShowLoading()
        }
    }
}

@Preview(name = "LeaguePlayerItem (Light)", showBackground = true)
@Preview(
    name = "LeaguePlayerItem (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun LeaguePlayerItemPreview() {
    FootballTheme {
        Surface {
            LeaguePlayerItem(
                players = PlayerStatistics.Response(
                    player = Player(
                        id = 1,
                        name = "Jorge Cuenca",
                        number = 4,
                        photo = "",
                        injured = false
                    ),
                    statistics = listOf(
                        PlayerStatistics.Response.Statistic(
                            team = PlayerStatistics.Response.Statistic.Team(
                                id = 1,
                                name = "Fulham",
                                logo = ""
                            ),
                            games = PlayerStatistics.Response.Statistic.Games(
                                position = "Defender",
                                rating = "7.350",
                                number = 4
                            )
                        )
                    )
                ),
                tabColorCode = 0xFF3D195BL
            )
        }
    }
}