package com.football.score.teams.ui.detail.tabItem

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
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
import designsystem.component.CommonPullToRefresh
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun TeamTransferScreen(
    modifier: Modifier = Modifier,
    onPlayerClick: (PlayerNav) -> Unit,
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    teamDetailViewModel.logEvent(AnalyticsEvent.TabName.TRANSFERS)

    var transfersResult by remember { mutableStateOf<Result<Transfers>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            teamDetailViewModel.getTeamTransfers(teamDetailViewModel.teamDetailInfo.teamId)
                .collectLatest {
                    transfersResult = it
                    delay(1000)
                    isRefreshing = false
                }
        }
    }

    LaunchedEffect(Unit) {
        teamDetailViewModel.getTeamTransfers(teamDetailViewModel.teamDetailInfo.teamId)
            .collectLatest {
                transfersResult = it
            }
    }
    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (transfersResult) {
            is Result.Error -> {
                TransfersError()
            }

            is Result.Success -> {
                val transfers = (transfersResult as Result.Success).data.response
                if (transfers?.isNotEmpty() == true) {
                    TeamTransferList(transfers = transfers, onPlayerClick = onPlayerClick)
                } else {
                    TransfersError()
                }
            }

            is Result.Loading -> {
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
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterStart),
                options = tabs,
                selectedOption = selectedOption,
                onOptionSelected = { selectedOption = it })
        }
        TeamPlayerTransferList(
            transfers = transfers,
            isIN = selectedOption == playersIn,
            onPlayerClick = onPlayerClick
        )

    }
}

@Composable
private fun TransfersError() {
    ItemError(
        type = stringResource(R.string.team),
        item = stringResource(R.string.transfers)
    )
}


@Composable
fun TeamPlayerTransferList(
    modifier: Modifier = Modifier,
    transfers: List<Transfers.Response?>?,
    isIN: Boolean,
    onPlayerClick: (PlayerNav) -> Unit,

    ) {
    LazyColumn(Modifier.padding(top = 10.dp, bottom = 10.dp)) {
        items(transfers ?: listOf()) { transfer ->
            if (transfer != null) {
                TeamPlayerTransferItem(
                    transfer = transfer, isIN = isIN, onPlayerClick = onPlayerClick
                )
            }
        }
    }
}

@Composable
fun TeamPlayerTransferItem(
    modifier: Modifier = Modifier,
    transfer: Transfers.Response,
    isIN: Boolean,
    onPlayerClick: (PlayerNav) -> Unit,

    ) {
    transfer.transfers?.forEach { transferItem ->

        Card(
            Modifier
                .fillMaxWidth()
                .padding(5.dp)
                .clickable {
                    if (isIN) {
                        transfer.player?.apply {

                            onPlayerClick.invoke(
                                PlayerNav(
                                    id = id.toStringOrEmpty(),
                                    teamName = transfer.transfers?.first()?.teams?.inX?.name.toStringOrEmpty(),
                                    name = name.toStringOrEmpty(),
                                    logo = photo.toStringOrEmpty()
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
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Box(Modifier.fillMaxWidth()) {
                    Text(
                        text = transferItem?.date?.toCustomDateFormat().toStringOrEmpty(),
                        modifier = Modifier
                            .wrapContentWidth()
                            .align(alignment = Alignment.TopEnd),
                        textAlign = TextAlign.End,
                        style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                    )
                    Text(
                        text = transfer.player?.name?.toStringOrEmpty().toStringOrEmpty(),
                        modifier = Modifier
                            .wrapContentWidth()
                            .align(Alignment.Center),
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontWeight = FontWeight.Bold, fontSize = 18.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.size(5.dp))
                Row(Modifier.align(Alignment.CenterHorizontally)) {

                    if (isIN) {
                        Text(
                            text = stringResource(id = R.string.from),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Text(
                            text = stringResource(id = R.string.to),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.size(10.dp))
                    if (isIN) {
                        AsyncImage(
                            model = transferItem?.teams?.inX?.logo,
                            contentDescription = null,
                            modifier = Modifier.size(25.dp)
                        )
                        Spacer(modifier = Modifier.size(5.dp))
                        Text(
                            text = transferItem?.teams?.inX?.name.toStringOrEmpty(),
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )
                    } else {
                        AsyncImage(
                            model = transferItem?.teams?.out?.logo,
                            contentDescription = null,
                            modifier = Modifier.size(25.dp)
                        )
                        Spacer(modifier = Modifier.size(5.dp))
                        Text(
                            text = transferItem?.teams?.out?.name.toStringOrEmpty(),
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )
                    }

                }
                MinSpace()
                Text(
                    text = if (transferItem?.type.equals(
                            "Free", true
                        )
                    ) stringResource(id = R.string.free_transfer) else stringResource(
                        id = R.string.fee_amount, transferItem?.type.toStringOrEmpty()
                    ),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp
                )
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