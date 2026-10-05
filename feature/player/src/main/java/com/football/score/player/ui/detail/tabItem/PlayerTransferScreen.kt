package com.football.score.player.ui.detail.tabItem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toCustomDateFormat
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Transfers
import com.football.model.navigation.PlayerNav
import com.football.score.player.ui.detail.PlayerDetailViewModel
import com.football.ui.FillSegmentedControl
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.BaseLayout
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun PlayerTransferScreen(
    modifier: Modifier = Modifier,
    onPlayerClick: (PlayerNav) -> Unit,
    teamDetailViewModel: PlayerDetailViewModel = hiltViewModel()
) {
    teamDetailViewModel.logEvent(AnalyticsEvent.TabName.TRANSFERS)
    var transfersResult by remember { mutableStateOf<Result<Transfers>>(Result.Loading()) }

    val coroutineScope = rememberCoroutineScope()
    fun fetchTransfers() {
        coroutineScope.launch {
            teamDetailViewModel.getPlayerTransfers(teamDetailViewModel.playerId).collectLatest {
                transfersResult = it
            }
        }
    }


    LaunchedEffect(Unit) {
        fetchTransfers()
    }
    BaseLayout {
        when (transfersResult) {
            is Result.Error -> {
                TransfersError(throwable = (transfersResult as Result.Error).exception, onRetry = {
                    fetchTransfers()
                })
            }

            is Result.Success -> {
                val transfers = (transfersResult as Result.Success).data.response
                if (transfers?.isNotEmpty() == true) {
                    TeamTransferList(transfers = transfers, onPlayerClick = onPlayerClick)
                } else {
                    TransfersError(onRetry = {

                    })
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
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
    val players_in = stringResource(R.string.players_in)
    var selectedOption by remember { mutableStateOf(players_in) }

    val tabs = listOf(
        stringResource(id = R.string.players_in),
        stringResource(id = R.string.players_out),
    )
    Column(modifier = Modifier.fillMaxSize()) {
        SmallSpace()
        Box(Modifier.padding(5.dp)) {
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
            isIN = selectedOption == players_in,
            onPlayerClick = onPlayerClick
        )

    }
}

@Composable
private fun TransfersError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
    ItemError(
        type = stringResource(R.string.player),
        item = stringResource(R.string.transfers),
        throwable = throwable,
        onRetry = onRetry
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

        F11Card(
            Modifier
                .fillMaxWidth()
                .padding(5.dp)
        ) {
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
                        fontSize = 12.sp,
                        style = TextStyle(fontWeight = FontWeight.Light)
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
                            fontSize = 12.sp,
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
                    // teams.out is the club the player left and teams.inX the club they joined.
                    if (isIN) {
                        FootImage(
                            url = transferItem?.teams?.out?.logo.toStringOrEmpty(),
                            contentDescription = null,
                            modifier = Modifier.size(25.dp)
                        )
                        Spacer(modifier = Modifier.size(5.dp))
                        Text(
                            text = transferItem?.teams?.out?.name.toStringOrEmpty(),
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )
                    } else {
                        FootImage(
                            url = transferItem?.teams?.inX?.logo,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(5.dp))
                        Text(
                            text = transferItem?.teams?.inX?.name.toStringOrEmpty(),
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
                    fontSize = 13.sp
                )
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "PlayerTransfer Loading (Light)", showBackground = true)
@Preview(
    name = "PlayerTransfer Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun PlayerTransferLoadingPreview() {
    FootballTheme {
        Surface {
            designsystem.component.BaseLayout {
                androidx.compose.material3.CircularProgressIndicator()
            }
        }
    }
}