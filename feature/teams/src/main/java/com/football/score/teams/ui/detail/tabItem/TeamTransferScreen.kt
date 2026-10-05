package com.football.score.teams.ui.detail.tabItem

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toCustomDateFormat
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Transfers
import com.football.model.navigation.PlayerNav
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.FillSegmentedControl
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.BaseLayout
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import designsystem.component.debounceClick
import designsystem.theme.FootballTheme

@Composable
fun TeamTransferScreen(
    modifier: Modifier = Modifier,
    onPlayerClick: (PlayerNav) -> Unit,
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    teamDetailViewModel.logEvent(AnalyticsEvent.TabName.TRANSFERS)

    val transfersResult by teamDetailViewModel.teamTransfers.collectAsStateWithLifecycle(Result.Loading())
    teamDetailViewModel.getTeamTransfers(teamDetailViewModel.teamDetailInfo.teamId)

    BaseLayout {
        when (transfersResult) {
            is Result.Error -> {
                TransfersError(throwable = (transfersResult as Result.Error).exception, onRetry = {
                    teamDetailViewModel.teamTransfers
                })
            }

            is Result.Success -> {
                val transfers = (transfersResult as Result.Success).data.response
                if (transfers?.isNotEmpty() == true) {
                    TeamTransferList(
                        transfers = transfers,
                        teamId = teamDetailViewModel.teamDetailInfo.teamId,
                        onPlayerClick = onPlayerClick
                    )
                } else {
                    TransfersError(onRetry = {
                        teamDetailViewModel.teamTransfers
                    })
                }
            }

            is Result.Loading -> {
                TeamTransfersLoading(
                    modifier = Modifier
                        .size(Dp.Infinity, 100.dp)
                        .padding(5.dp) // Adjust size as needed)
                )
            }

            null -> {
                TeamTransfersLoading(
                    modifier = Modifier
                        .size(Dp.Infinity, 100.dp)
                        .padding(5.dp) // Adjust size as needed)
                )
            }
        }
    }
}

@Composable
fun TeamTransferList(
    modifier: Modifier = Modifier,
    transfers: List<Transfers.Response?>?,
    teamId: String,
    onPlayerClick: (PlayerNav) -> Unit,
) {
    val playersIn = stringResource(R.string.players_in)
    var selectedOption by remember { mutableStateOf(playersIn) }

    val tabs = listOf(
        stringResource(id = R.string.players_in),
        stringResource(id = R.string.players_out),
    )
    Column(modifier = Modifier.fillMaxSize()) {
        SmallSpace()
        Box(Modifier.padding(start = 5.dp)) {
            FillSegmentedControl(
                options = tabs,
                selectedOption = selectedOption,
                onOptionSelected = { selectedOption = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterStart)
            )
        }
        TeamPlayerTransferList(
            transfers = transfers,
            teamId = teamId,
            isIN = selectedOption == playersIn,
            onPlayerClick = onPlayerClick
        )

    }
}

@Composable
private fun TransfersError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
    ItemError(
        type = stringResource(R.string.team),
        item = stringResource(R.string.transfers),
        onRetry = onRetry,
        throwable = throwable
    )
}


@Composable
fun TeamPlayerTransferList(
    modifier: Modifier = Modifier,
    transfers: List<Transfers.Response?>?,
    teamId: String,
    isIN: Boolean,
    onPlayerClick: (PlayerNav) -> Unit,

    ) {
    // The API returns each player's whole transfer history, so keep only the moves where
    // this team is the buyer (Players in) or the seller (Players out).
    val rows = remember(transfers, teamId, isIN) {
        val id = teamId.toIntOrNull()
        transfers.orEmpty().filterNotNull().mapNotNull { player ->
            val moves = player.transfers?.filter { move ->
                (if (isIN) move?.teams?.inX else move?.teams?.out)?.id == id
            }
            if (moves.isNullOrEmpty()) null else player.copy(transfers = moves)
        }
    }
    if (rows.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            TransfersError(onRetry = {})
        }
        return
    }
    LazyColumn(Modifier.padding(top = 10.dp, bottom = 10.dp)) {
        items(rows) { transfer ->
            TeamPlayerTransferItem(
                transfer = transfer, isIN = isIN, onPlayerClick = onPlayerClick
            )
        }
    }
}

@Composable
fun TeamPlayerTransferItem(
    modifier: Modifier = Modifier,
    transfer: Transfers.Response,
    isIN: Boolean,
    onPlayerClick: (PlayerNav) -> Unit,
    viewModel: TeamDetailViewModel = hiltViewModel()
) {
    var teamColor = viewModel.tabColor.collectAsStateWithLifecycle(0xFF4CAF50)

    transfer.transfers?.forEach { transferItem ->

        F11Card(
            Modifier
                .fillMaxWidth()
                .padding(5.dp)
                .debounceClick {
                    if (isIN) {
                        transfer.player?.apply {

                            onPlayerClick.invoke(
                                PlayerNav(
                                    id = id.toStringOrEmpty(),
                                    teamName = transfer.transfers?.first()?.teams?.inX?.name.toStringOrEmpty(),
                                    name = name.toStringOrEmpty(),
                                    logo = photo.toStringOrEmpty(),
                                    colorCode = teamColor.value
                                )
                            )
                        }


                    } else {
                        transfer.player?.apply {
                            onPlayerClick.invoke(
                                PlayerNav(
                                    id = id.toStringOrEmpty(),
                                    teamName = transfer.transfers?.first()?.teams?.out?.name.toStringOrEmpty(),
                                    name = name.toStringOrEmpty(),
                                    logo = photo.toStringOrEmpty()
                                )
                            )
                        }
                    }
                }) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .padding(8.dp)
            ) {
                Row(
                    Modifier
                        .weight(0.6f)
                        .fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = transfer.player?.photo.toStringOrEmpty(),
                        placeholder = painterResource(R.drawable.ic_default_user),
                        error = painterResource(R.drawable.ic_default_user),
                        contentDescription = null,
                        modifier = Modifier
                            .size(40.dp)
                            .align(Alignment.CenterVertically)
                            .clip(CircleShape)
                    )
                    MinSpace()
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = transfer.player?.name?.toStringOrEmpty().toStringOrEmpty(),
                            modifier = Modifier
                                .wrapContentWidth(),
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                fontWeight = FontWeight.Bold, fontSize = 18.sp
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = transferItem?.date?.toCustomDateFormat().toStringOrEmpty(),
                            modifier = Modifier
                                .wrapContentWidth(),
                            textAlign = TextAlign.End,
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                        )
                    }


                }

                Column(
                    modifier = Modifier
                        .weight(0.4f)
                        .align(Alignment.CenterVertically),
                    verticalArrangement = Arrangement.SpaceAround,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    if (isIN) {
                        Text(
                            text = stringResource(id = R.string.from),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Text(
                            text = stringResource(id = R.string.to),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    // teams.inX is the buying club and teams.out the selling one, so an incoming
                    // player shows where they came from and an outgoing one where they went.
                    Row {
                        if (isIN) {
                            FootImage(
                                url = transferItem?.teams?.out?.logo.toStringOrEmpty(),
                                contentDescription = null,
                                modifier = Modifier.size(25.dp)
                            )
                            MinSpace()
                            Text(
                                text = transferItem?.teams?.out?.name.toStringOrEmpty(),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        } else {
                            FootImage(
                                url = transferItem?.teams?.inX?.logo.toStringOrEmpty(),
                                contentDescription = null,
                                modifier = Modifier.size(25.dp)
                            )
                            MinSpace()
                            Text(
                                text = transferItem?.teams?.inX?.name.toStringOrEmpty(),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                    Text(
                        text = if (transferItem?.type.equals(
                                "Free", true
                            )
                        ) stringResource(id = R.string.free_transfer) else stringResource(
                            id = R.string.fee_amount, transferItem?.type.toStringOrEmpty()
                        ),
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp, maxLines = 1
                    )
                }


            }
        }
    }
}

@Composable
fun TeamTransfersLoading(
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
    LazyColumn {
        item {
            Column {
                MinSpace()
                Box(
                    modifier = modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = colors,
                                startX = translateX,
                                endX = translateX + 500f
                            ), RoundedCornerShape(4.dp)
                        )
                )
                SmallSpace()
            }
        }
        items(20) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(800.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = colors,
                            startX = translateX,
                            endX = translateX + 500f
                        ), RoundedCornerShape(4.dp)
                    )
            )
            MinSpace()
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "TeamTransfer Loading (Light)", showBackground = true)
@Preview(
    name = "TeamTransfer Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun TeamTransferLoadingPreview() {
    FootballTheme {
        Surface {
            TeamTransfersLoading(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .padding(5.dp)
            )
        }
    }
}


@Preview(name = "TeamTransfersLoading Component", showBackground = true)
@Composable
fun TeamTransfersLoadingComponentPreview() {
    FootballTheme {
        Surface {
            TeamTransfersLoading()
        }
    }
}