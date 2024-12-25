package com.football.score.teams.ui.detail.tabItem

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.football.common.R
import com.football.common.extensions.toCustomDateFormat
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Transfers
import com.football.model.navigation.PlayerNav
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.component.CommonPullToRefresh
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun TeamTransferScreen(
    modifier: Modifier = Modifier,
    teamId: String,
    onPlayerClick: (PlayerNav) -> Unit,
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }

    var transfersResult by remember { mutableStateOf<Result<Transfers>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            teamDetailViewModel.getTeamTransfers(teamId).collectLatest {
                transfersResult = it
                delay(1000)
                isRefreshing = false
            }
        }
    }

    LaunchedEffect(Unit) {
        teamDetailViewModel.getTeamTransfers(teamId).collectLatest {
            transfersResult = it
        }
    }
    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (transfersResult) {
            is Result.Error -> {
                Error(errorType = ErrorType.TRANSFERS)
            }

            is Result.Success -> {
                val transfers = (transfersResult as Result.Success).data.response
                if (transfers?.isNotEmpty() == true) {
                    TeamTransferList(transfers = transfers, onPlayerClick = onPlayerClick)
                } else {
                    Error(errorType = ErrorType.TRANSFERS)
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
    var selectedOption by remember { mutableStateOf("Players in") }

    val tabs = listOf(
        stringResource(id = R.string.players_in),
        stringResource(id = R.string.players_out),
    )
    Column(modifier = Modifier.fillMaxSize()) {
        SmallSpace()
        Box(Modifier.padding(start = 5.dp)) {
            SegmentedControl(
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterStart),
                options = tabs,
                selectedOption = selectedOption,
                onOptionSelected = { selectedOption = it })
        }
        TeamPlayerTransferList(
            transfers = transfers,
            isIN = selectedOption == "Players in",
            onPlayerClick = onPlayerClick
        )

    }
}

@Composable
fun SegmentedControl(
    modifier: Modifier,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    Row(
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.inverseOnSurface, shape = RoundedCornerShape(16.dp)
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { option ->
            val isSelected = option == selectedOption
            Button(
                modifier = Modifier
                    .height(30.dp)
                    .weight(1f),
                onClick = { onOptionSelected(option) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) Color.Gray else Color.Transparent,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 4.dp, horizontal = 16.dp),
            ) {
                Text(
                    text = option,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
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
                        fontSize = 14.sp,
                    )
                    Text(
                        text = transfer.player?.name?.toStringOrEmpty().toStringOrEmpty(),
                        modifier = Modifier
                            .wrapContentWidth()
                            .align(Alignment.Center),
                        textAlign = TextAlign.Center,
                        style = androidx.compose.ui.text.TextStyle(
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