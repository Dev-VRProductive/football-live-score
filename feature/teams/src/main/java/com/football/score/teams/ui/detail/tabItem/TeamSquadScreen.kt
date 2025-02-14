package com.football.score.teams.ui.detail.tabItem

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Player
import com.football.model.PlayerSquad
import com.football.model.navigation.PlayerNav
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.ItemError
import designsystem.component.BaseLayout
import designsystem.component.MinSpace
import designsystem.component.SmallSpace

@Composable
fun TeamSquadScreen(
    modifier: Modifier = Modifier,
    onPlayerClick: ((PlayerNav) -> Unit),
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    teamDetailViewModel.logEvent(AnalyticsEvent.TabName.SQUAD)
    val playerSquadResult by teamDetailViewModel.teamPlayers.collectAsStateWithLifecycle(Result.Loading())
    BaseLayout {
        when (playerSquadResult) {
            is Result.Error -> {
                SquadError(throwable = (playerSquadResult as Result.Error).exception, onRetry = {
                    teamDetailViewModel.teamPlayers
                })
            }

            is Result.Success -> {
                val squad = (playerSquadResult as Result.Success).data.response
                if (squad.isNotEmpty()) {
                    teamDetailViewModel.appendPlayerIds(squad.firstOrNull()?.players)
                    TeamSquadList(squad = squad.firstOrNull(), onPlayerClick = onPlayerClick)
                } else {
                    SquadError(onRetry = {
                        teamDetailViewModel.teamPlayers

                    })
                }
            }

            is Result.Loading -> {
                SquadLoading(
                    modifier = Modifier
                        .padding(5.dp) // Adjust size as needed)

                )
            }

            else -> {
                SquadLoading(
                    modifier = Modifier
                        .padding(5.dp) // Adjust size as needed)

                )
            }
        }
    }
}

@Composable
private fun SquadError(throwable: Throwable?= Exception(), onRetry:()->Unit) {
    ItemError(
        type = stringResource(R.string.team),
        item = stringResource(R.string.squad),
        throwable = throwable,
        onRetry = onRetry
    )
}

@Composable
private fun PositionIcon(position: String) {
    when (position) {
        stringResource(R.string.keepers) -> {
            SquadTypeIcon(drawableInt = R.drawable.ic_keeper_icon)
        }

        stringResource(R.string.defenders) -> {
            SquadTypeIcon(drawableInt = R.drawable.ic_defenders_icon)

        }

        stringResource(R.string.midfielders) -> {
            SquadTypeIcon(drawableInt = R.drawable.ic_midfielders_icon)

        }

        stringResource(R.string.forwards) -> {
            SquadTypeIcon(drawableInt = R.drawable.ic_forwards_icons)
        }
    }
}

@Composable
fun SquadTypeIcon(modifier: Modifier = Modifier, @DrawableRes drawableInt: Int) {
    Icon(painter = painterResource(drawableInt), contentDescription = null, modifier = Modifier.size(25.dp))
}

@Composable
fun TeamSquadList(
    modifier: Modifier = Modifier,
    squad: PlayerSquad.Response?,
    onPlayerClick: ((PlayerNav) -> Unit),
) {
    val teamName = squad?.team?.name.toStringOrEmpty()
    val positions = listOf(
        stringResource(R.string.keepers) to squad?.players?.filter { it?.position == "Goalkeeper" },
        stringResource(R.string.defenders) to squad?.players?.filter { it?.position == "Defender" },
        stringResource(R.string.midfielders) to squad?.players?.filter { it?.position == "Midfielder" },
        stringResource(R.string.forwards) to squad?.players?.filter { it?.position == "Attacker" }
    )
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        positions.forEach { (position, players) ->
            if (players?.isNotEmpty() == true) {
                // Section Header
                item {
                    Row (verticalAlignment = Alignment.CenterVertically){
                        PositionIcon(position)
                        MinSpace()
                        Text(
                            text = position,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }

                // Spacing between sections
                item { MinSpace() }

                // Players Grid
                items(players.chunked(2)) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            PlayerItem(
                                playerItem = item,
                                teamName = teamName,
                                onPlayerClick = onPlayerClick,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Add spacer if the row is not full
                        if (rowItems.size < 2) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }


}


@Composable
private fun PlayerItem(
    modifier: Modifier,
    playerItem: Player?,
    onPlayerClick: (PlayerNav) -> Unit,
    teamName: String,
    viewModel: TeamDetailViewModel = hiltViewModel()
) {
    var teamColor = viewModel.tabColor.collectAsStateWithLifecycle(0xFF4CAF50)

    playerItem?.apply {
        Row(
            modifier
                .fillMaxWidth()
                .clickable {
                    onPlayerClick.invoke(
                        PlayerNav(
                            id = id.toStringOrEmpty(),
                            teamName = teamName.toStringOrEmpty(),
                            name = name.toStringOrEmpty(),
                            logo = photo.toStringOrEmpty(),
                            colorCode = teamColor.value
                        )
                    )
                }
                .padding(top = 5.dp)) {
            Box(Modifier.size(55.dp)) {
                AsyncImage(
                    model = photo.toStringOrEmpty(),
                    placeholder = painterResource(R.drawable.ic_default_user),
                    error = painterResource(R.drawable.ic_default_user),
                    contentDescription = "Photo",
                    modifier = Modifier
                        .size(50.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                )
                if (number != null) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .background(
                                color = MaterialTheme.colorScheme.onPrimary,
                                CircleShape
                            )
                            .border(
                                border = BorderStroke(1.dp, Color(0x1A000000)),
                                CircleShape
                            )
                            .sizeIn(minWidth = 20.dp, minHeight = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = number.toStringOrEmpty(),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(4.dp),
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                }

            }
            Spacer(modifier = Modifier.size(15.dp))
            Column(Modifier.align(Alignment.CenterVertically)) {
                Text(text = name.toStringOrEmpty(), style = TextStyle(fontSize = 14.sp))
                age?.let {
                    Text(text = "$age yrs", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun SquadLoading(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(
        Color.LightGray.copy(alpha = 0.4f),
        Color.LightGray.copy(alpha = 0.1f),
        Color.LightGray.copy(alpha = 0.4f)
    )
) {
    val transition = rememberInfiniteTransition()
    val translateX by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500)
        )
    )
    Column {

        SquadShimmerItem(modifier, colors, translateX)
        SquadShimmerItem(modifier, colors, translateX)
        SquadShimmerItem(modifier, colors, translateX)
        SquadShimmerItem(modifier, colors, translateX)

    }
}

@Composable
private fun SquadShimmerItem(
    modifier: Modifier,
    colors: List<Color>,
    translateX: Float
) {
    LazyColumn {
        item {
            Column {
                MinSpace()
                Box(Modifier.fillMaxWidth()) {
                    Box(
                        modifier = modifier
                            .width(40.dp)
                            .height(10.dp)
                            .align(Alignment.TopStart)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = colors,
                                    startX = translateX,
                                    endX = translateX + 500f
                                ), RoundedCornerShape(4.dp)
                            )
                    )
                }
                SmallSpace()
            }
        }

        items(2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = colors,
                                startX = translateX,
                                endX = translateX + 500f
                            ), RoundedCornerShape(4.dp)
                        )
                )
                Box(
                    modifier = modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = colors,
                                startX = translateX,
                                endX = translateX + 500f
                            ), RoundedCornerShape(4.dp)
                        )
                )

            }

            MinSpace()
        }
    }
}