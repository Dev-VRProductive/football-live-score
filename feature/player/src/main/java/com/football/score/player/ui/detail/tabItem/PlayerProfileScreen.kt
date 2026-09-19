package com.football.score.player.ui.detail.tabItem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toIntOrZero
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toStringOrHypen
import com.football.common.result.Result
import com.football.model.PlayerStatistics
import com.football.score.player.ui.detail.PlayerDetailViewModel
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.BaseLayout
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.component.Space
import designsystem.theme.FootballTheme

@Composable
fun PlayerProfileScreen(
    modifier: Modifier = Modifier, viewModel: PlayerDetailViewModel = hiltViewModel()
) {
    val profileState =
        viewModel.profileState.collectAsStateWithLifecycle(initialValue = Result.Loading())
    viewModel.logEvent(AnalyticsEvent.TabName.PROFILE)
    val info = profileState.value
    BaseLayout {
        when (info) {
            is Result.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    PlayerProfileError(throwable = info.exception, onRetry = {
                        viewModel.profileState
                    })
                }
            }

            is Result.Loading<*> -> {
                CircularProgressIndicator()
            }

            is Result.Success -> {
                LazyColumn(Modifier.fillMaxSize()) {
                    item {
                        info.data?.let { PlayerBioData(it) }
                    }
                    item {
                        info.data?.let { PlayerPosition(it) }
                    }
                }
            }
        }
    }

}

@Composable
private fun PlayerProfileError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
    ItemError(
        type = stringResource(R.string.player),
        item = stringResource(R.string.profile),
        throwable = throwable,
        onRetry = onRetry
    )
}

@Composable
fun PlayerPosition(data: PlayerStatistics.Response) {
    data.apply {

        F11Card(
            Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row {
                Column(
                    Modifier
                        .weight(1f)
                        .padding(start = 10.dp, top = 10.dp),
                    horizontalAlignment = Alignment.Start
                ) {

                    Text(
                        text = stringResource(id = R.string.position), style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ), fontSize = 12.sp
                    )
                    SmallSpace()

                    Text(
                        text = stringResource(id = R.string.primary),
                        style = TextStyle(fontWeight = FontWeight.Bold),
                        fontSize = 12.sp

                    )
                    MinSpace()
                    Text(
                        text = statistics?.firstOrNull()?.games?.position.toStringOrHypen(),
                        style = MaterialTheme.typography.titleSmall,
                        fontSize = 12.sp

                    )


                }

                Column(
                    Modifier
                        .weight(1f)
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = R.drawable.football_ground_grey),
                            contentDescription = "Background",
                            modifier = Modifier.height(150.dp),
                            contentScale = ContentScale.Crop
                        )
                        val position = statistics?.firstOrNull()?.games?.position
                        Column(Modifier.align(Alignment.BottomCenter)) {
                            SmallSpace()
                            if (position != null) {
                                when (position.lowercase()) {
                                    "goalkeeper" -> {
                                        MinSpace()
                                        Position("GK")
                                    }

                                    "defender" -> {
                                        MinSpace()
                                        Position("D")
                                        Space()
                                    }

                                    "midfielder" -> {
                                        MinSpace()
                                        Position("DM")
                                        Space()
                                        Space()
                                    }

                                    "forward" -> {
                                        MinSpace()
                                        Position("F")
                                        Space()
                                        Space()
                                        Space()
                                    }

                                    "attacker" -> {
                                        MinSpace()
                                        Position("A")
                                        Space()
                                        Space()
                                        Space()
                                        Space()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Position(s: String) {
    Text(
        s,
        modifier = Modifier
            .background(
                MaterialTheme.colorScheme.primaryContainer, CircleShape
            )
            .padding(
                start = 8.dp, end = 8.dp, top = 2.dp, bottom = 2.dp
            ),
        fontSize = 11.sp,
        style = TextStyle(fontWeight = FontWeight.Bold, color = Color.White)
    )
}

@Composable
private fun PlayerBioData(data: PlayerStatistics.Response) {
    data.apply {

        F11Card(Modifier.padding(10.dp)) {
            Column {
                Row(Modifier.padding(top = 5.dp, bottom = 5.dp)) {
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = player?.height.toStringOrHypen(), fontSize = 12.sp)
                        Text(
                            text = stringResource(id = R.string.height),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                        )
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = player?.age.toStringOrHypen().plus(" yrs"),
                            style = TextStyle(fontSize = 12.sp)
                        )
                        Text(
                            text = player?.birth?.date.toStringOrHypen(),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                        )
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = player?.nationality.toStringOrHypen(),
                            style = TextStyle(fontSize = 12.sp)
                        )
                        Text(
                            text = stringResource(id = R.string.country),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                        )
                    }
                }
                Row(Modifier.padding(top = 5.dp, bottom = 5.dp)) {
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = statistics?.firstOrNull()?.games?.number.toStringOrHypen(),
                            fontSize = 12.sp
                        )
                        Text(
                            text = stringResource(id = R.string.shirt),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                        )
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = player?.weight.toStringOrHypen(), fontSize = 12.sp)
                        Text(
                            text = stringResource(id = R.string.weight),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                        )
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = player?.birth?.place.toStringOrHypen(),
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp
                        )
                        Text(
                            text = stringResource(id = R.string.birth_place),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                        )
                    }
                }
                HorizontalDivider()
                Row(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(5.dp)
                ) {
                    SmallTeamIcon(
                        modifier = Modifier.size(25.dp),
                        url = statistics?.firstOrNull()?.team?.logo.toStringOrEmpty()
                    )
                    MinSpace()
                    Text(
                        text = statistics?.firstOrNull()?.team?.name.toStringOrEmpty().plus(",")
                            .plus(
                                statistics?.firstOrNull()?.league?.season.toStringOrEmpty(),
                            ), fontSize = 12.sp

                    )
                }
                Row(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(start = 10.dp, end = 10.dp, top = 5.dp, bottom = 5.dp)
                ) {
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = statistics?.firstOrNull()?.games?.appearences.toStringOrHypen(),
                            fontSize = 12.sp
                        )
                        Text(
                            text = stringResource(id = R.string.matches),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                        )
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${statistics?.firstOrNull()?.penalty?.saved.toIntOrZero()}/${statistics?.firstOrNull()?.penalty?.won.toIntOrZero()}",
                            fontSize = 12.sp
                        )
                        Text(
                            text = stringResource(id = R.string.saved_penalties),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "PlayerProfile Loading (Light)", showBackground = true)
@Preview(
    name = "PlayerProfile Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun PlayerProfileLoadingPreview() {
    FootballTheme {
        Surface {
            designsystem.component.BaseLayout {
                androidx.compose.material3.CircularProgressIndicator()
            }
        }
    }
}