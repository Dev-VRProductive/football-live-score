package com.football.score.league.detail.tabItem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.model.PlayerStatistics
import com.football.model.navigation.PlayerNav
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.BaseLayout
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.component.debounceClick
import designsystem.theme.FootballTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun LeaguePlayersScreen(
    modifier: Modifier = Modifier,
    onPlayerClick: (PlayerNav) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {

    LaunchedEffect(Unit){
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

    if (season.isNotEmpty()) {
        val lazyPagingItems =
            viewModel.getLeaguePlayers(
                leagueId = leagueId.toIntOrNull(),
                season = season.toIntOrNull()
            )
                .collectAsLazyPagingItems()


        LazyColumn(Modifier.fillMaxSize()) {
            items(lazyPagingItems.itemCount) { index ->
                val item = lazyPagingItems[index]
                item?.let {
                    LeaguePlayerItem(players = item, onPlayerClick = onPlayerClick)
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
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {
    val tabColor = viewModel.tabColor.collectAsStateWithLifecycle(0xFF4CAF50)
    val tabColorVal = remember(tabColor.value) { Color(tabColor.value.toLong().or(0xFF000000)) }
    val player = players?.player
    val statistic = players?.statistics?.firstOrNull()
    val jerseyNumberVal = remember(players) {
        val num = players?.statistics?.firstNotNullOfOrNull { it?.games?.number } ?: player?.number
        if (num != null && num > 0) num else null
    }
    val ratingString = statistic?.games?.rating ?: ""
    val ratingValue = ratingString.toDoubleOrNull() ?: 0.0
    val ratingColor = when {
        ratingValue >= 7.5 -> Color(0xFF4CAF50) // Green
        ratingValue >= 6.5 -> Color(0xFFFFA000) // Orange
        ratingValue > 0.0 -> Color(0xFFF44336)  // Red
        else -> Color.Gray
    }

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
        modifier = Modifier
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .fillMaxWidth()
            .debounceClick {
                player?.let {
                    onPlayerClick?.invoke(
                        PlayerNav(
                            id = it.id.toStringOrEmpty(),
                            teamName = statistic?.team?.name.toStringOrEmpty(),
                            logo = it.photo.toStringOrEmpty(),
                            name = it.name.toStringOrEmpty(),
                            colorCode = tabColor.value
                        )
                    )
                }
            }
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Player Profile Image Section
            Box(
                modifier = Modifier.size(62.dp),
                contentAlignment = Alignment.Center
            ) {
                FootImage(
                    url = player?.photo.toStringOrEmpty(),
                    contentDescription = "Photo",
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                )

                if (jerseyNumberVal != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(tabColorVal)
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = jerseyNumberVal.toStringOrEmpty(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (player?.injured == true) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, Color.Red.copy(alpha = 0.3f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            modifier = Modifier.size(14.dp),
                            tint = Color.Red,
                            contentDescription = "Injured"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(18.dp))

            // Information Center Section
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player?.name.toStringOrEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )

                if (positionLabel.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = positionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                androidx.compose.foundation.shape.RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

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
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }

            // Rating Badge (Right-aligned)
            if (ratingString.isNotEmpty() && ratingValue > 0.0) {
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ratingColor.copy(alpha = 0.12f))
                        .border(1.5.dp, ratingColor.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ratingString,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ratingColor
                    )
                }
            }
        }
    }


}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "LeaguePlayers Loading (Light)", showBackground = true)
@Preview(name = "LeaguePlayers Loading (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun LeaguePlayersLoadingPreview() {
    FootballTheme {
        Surface {
            ShowLoading()
        }
    }
}