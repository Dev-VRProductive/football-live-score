package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toIntOrZero
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toStringOrHypen
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.FixturePredictions
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.Form
import com.football.ui.HeaderItem
import com.football.ui.ItemError
import com.football.ui.TableItem
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.MinSpace
import designsystem.component.PredictionLoading
import designsystem.component.SmallFlagIcon
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber

@Composable
fun PredictionScreen(
    modifier: Modifier = Modifier,
    fixtureId: String,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }
    
    val fixturePredictionsResult by produceState<Result<FixturePredictions>>(
        initialValue = Result.Loading(),
        key1 = fixtureId,
        key2 = refreshTrigger
    ) {
        matchDetailViewModel.getPredictions(fixtureId).collectLatest {
            value = it
        }
    }

    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        refreshTrigger++
        coroutineScope.launch {
            delay(1000)
            isRefreshing = false
        }
    }
    matchDetailViewModel.logEvent(AnalyticsEvent.TabName.PREDICTIONS)
    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {

        when (fixturePredictionsResult) {
            is Result.Error -> {
                PredictionsError(
                    (fixturePredictionsResult as Result.Error).exception,
                    onRetry = onRefresh
                )
            }

            is Result.Success -> {
                val schedule = (fixturePredictionsResult as Result.Success).data.response
                if (schedule?.isEmpty() == true) {
                    PredictionsError(onRetry = onRefresh)
                } else {
                    PredictionListing(
                        predictions = (fixturePredictionsResult as Result.Success).data.response
                    )
                }
            }

            is Result.Loading -> {
                PredictionLoading(

                    modifier = Modifier
                        .size(Dp.Infinity, 200.dp)
                        .padding(5.dp) // Adjust size as needed
                )
            }
        }
    }
}


@Composable
private fun PredictionsError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
    ItemError(
        type = stringResource(R.string.match),
        item = stringResource(R.string.predictions),
        onRetry = onRetry,
        throwable = throwable
    )
}

@Composable
fun PredictionListing(
    modifier: Modifier = Modifier,
    predictions: List<FixturePredictions.Response?>?
) {
    Column(modifier = Modifier.fillMaxSize()) {
        predictions?.firstOrNull()?.let { predictions ->
            PredictionsUI(predictions = predictions)
        }
    }
}

@Composable
fun PredictionsUI(
    predictions: FixturePredictions.Response,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {

    var fixtureEventsResult by remember {
        mutableStateOf<FixtureDetail.Response?>(
            null
        )
    }

    LaunchedEffect(predictions) {
        matchDetailViewModel.matchDetails.collectLatest {
            if (it is Result.Success) {
                fixtureEventsResult = it.data
            } else if (it is Result.Loading) {
                fixtureEventsResult = null
            }
        }
    }

    LazyColumn {

        item {
            WinnerPredictions(
                predictions.predictions!!,
                fixtureEventsResult,
                onShareClick = { matchDetailViewModel.logSharePrediction() })
        }
        item {
            Last5Matches(predictions)
        }

        item {
            PredictionLeagueStats(predictions)
        }

    }
}

@Composable
private fun WinnerPredictions(
    predictions: FixturePredictions.Response.Predictions,
    fixtureEventsResult: FixtureDetail.Response?,
    onShareClick: () -> Unit
) {
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Winner Section
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.fx_winner_predictor),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                MinSpace()
                Icon(
                    painter = painterResource(R.drawable.ic_predictor),
                    tint = MaterialTheme.colorScheme.primary,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.weight(1f))

                val context = androidx.compose.ui.platform.LocalContext.current
                androidx.compose.material3.IconButton(onClick = {
                    onShareClick()
                    val home = fixtureEventsResult?.teams?.home?.name ?: "Home"
                    val away = fixtureEventsResult?.teams?.away?.name ?: "Away"
                    val shareText = "⚽ Match Prediction: $home vs $away\n" +
                            "Home Win: ${predictions.percent?.home ?: "0"}%\n" +
                            "Draw: ${predictions.percent?.draw ?: "0"}%\n" +
                            "Away Win: ${predictions.percent?.away ?: "0"}%\n\n" +
                            "Check full stats on Format11: https://play.google.com/store/apps/details?id=${context.packageName}"

                    val sendIntent = android.content.Intent().apply {
                        action = android.content.Intent.ACTION_SEND
                        putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                        type = "text/plain"
                    }
                    val shareIntent =
                        android.content.Intent.createChooser(sendIntent, "Share Prediction")
                    context.startActivity(shareIntent)
                }) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share Prediction",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    Modifier.weight(10f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    SmallTeamIcon(
                        url = fixtureEventsResult?.teams?.home?.logo.toStringOrEmpty(),
                        contentDescription = null,
                        modifier = Modifier.size(55.dp)
                    )
                    SmallSpace()
                    Text(
                        text = predictions.percent?.home.toStringOrEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold

                    )
                }
                Column(
                    Modifier.weight(10f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_matches),
                        tint = MaterialTheme.colorScheme.primary,
                        contentDescription = null,
                        modifier = Modifier.size(55.dp)
                    )
                    SmallSpace()
                    Text(
                        text = "Draw ${predictions.percent?.draw}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(
                    Modifier.weight(10f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    SmallTeamIcon(
                        url = fixtureEventsResult?.teams?.away?.logo.toStringOrEmpty(),
                        contentDescription = null,
                        modifier = Modifier.size(55.dp)
                    )
                    SmallSpace()
                    Text(
                        text = predictions.percent?.away.toStringOrEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold

                    )
                }
            }

            }
            MinSpace()
            HorizontalDivider(modifier = Modifier.fillMaxWidth())
            MinSpace()
            Row(Modifier.fillMaxWidth()) {

                Column(modifier = Modifier.weight(1f)) {

                    Row {
                        Icon(painter = painterResource(R.drawable.goal), contentDescription = null)
                        MinSpace()
                        Text(
                            text = stringResource(R.string.goal_predictions),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row {
                        Text(
                            text = stringResource(
                                R.string.home_goals,
                                predictions.goals?.home.toStringOrHypen()
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        MinSpace()
                        Text(
                            text = stringResource(
                                R.string.away_goals,
                                predictions.goals?.away.toStringOrHypen()
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {

                    Text(
                        stringResource(R.string.advice),
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,

                        )
                    MinSpace()
                    Text(
                        text = "${predictions.advice}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }

            }


            // Goals Section


        }
    }



@Composable
fun Last5Matches(
    predictions: FixturePredictions.Response
) {
    predictions.teams?.home?.league?.form?.let {
        F11Card(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                val forms = predictions.teams?.home?.league?.form?.toCharArray()
                val totalMatches =  forms?.take(5)?.size
                Row {
                    Icon(
                        painter = painterResource(R.drawable.ic_matches),
                        contentDescription = null
                    )
                    Timber.e("LastMatches: ${totalMatches}")
                    SmallSpace()
                    Text(text = stringResource(id = R.string.last_n_matches,totalMatches.toStringOrEmpty()))
                }
                SmallSpace()
                Row {
                    SmallFlagIcon(
                        url = predictions.teams?.home?.logo.toStringOrEmpty(),
                        contentDescription = "League",
                        modifier = Modifier.size(35.dp)
                    )
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(
                        text = predictions.teams?.home?.name.toStringOrEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(0.5f)
                    )
                    Row(modifier = Modifier.weight(0.4f), horizontalArrangement = Arrangement.End) {
                        val forms = predictions.teams?.home?.league?.form?.toCharArray()
                        forms?.take(5)?.forEach {
                            Last5MatchItem(it)
                        }
                    }
                }
                MinSpace()
                Row {
                    SmallFlagIcon(
                        url = predictions.teams?.away?.logo.toStringOrEmpty(),
                        contentDescription = "League",
                        modifier = Modifier.size(35.dp)
                    )
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(
                        text = predictions.teams?.away?.name.toStringOrEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(0.5f)

                    )
                    Row(modifier = Modifier.weight(0.4f), horizontalArrangement = Arrangement.End) {
                        val forms = predictions.teams?.away?.league?.form?.toCharArray()
                        forms?.take(5)?.forEach {
                            Last5MatchItem(it)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.Last5MatchItem(ch: Char) {
    Form(
        ch,
        modifier = Modifier
            .size(20.dp)
            .align(Alignment.CenterVertically)
            .clip(CircleShape)
    )
}

@Composable
fun PredictionLeagueStats(
    predictions: FixturePredictions.Response
) {
    F11Card(
        Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 8.dp),
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row {
                SmallFlagIcon(
                    url = predictions.league?.logo.toStringOrEmpty(),
                    contentDescription = "League",
                    modifier = Modifier
                        .size(35.dp)
                        .align(alignment = Alignment.CenterVertically)
                )
                Spacer(modifier = Modifier.padding(4.dp))

                Column {
                    Text(
                        text = predictions.league?.name.toStringOrEmpty(),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
            MinSpace()
            HorizontalDivider()
            SmallSpace()
            Row(Modifier.align(Alignment.End)) {
                HeaderItem(title = "PL", modifier = Modifier.defaultMinSize(minWidth = 25.dp))
                HeaderItem(title = "W", modifier = Modifier.defaultMinSize(minWidth = 25.dp))
                HeaderItem(title = "D", modifier = Modifier.defaultMinSize(minWidth = 25.dp))
                HeaderItem(title = "L", modifier = Modifier.defaultMinSize(minWidth = 25.dp))
                HeaderItem(title = "+/-", modifier = Modifier.defaultMinSize(minWidth = 45.dp))
                HeaderItem(title = "GD", modifier = Modifier.defaultMinSize(minWidth = 25.dp))
                HeaderItem(
                    title = "PTS",
                    modifier = Modifier
                        .defaultMinSize(minWidth = 30.dp)
                        .padding(end = 5.dp)
                )
            }
            SmallSpace()
            predictions.teams?.home?.apply {

                Row(modifier = Modifier.fillMaxWidth()) {
                    SmallFlagIcon(
                        modifier = Modifier.size(35.dp),
                        url = logo.toStringOrEmpty(),
                        contentDescription = "Home"
                    )
                    MinSpace()
                    Text(
                        text = name.toStringOrEmpty(),
                        modifier = Modifier.weight(.3f),
                        style = MaterialTheme.typography.titleSmall

                    )
                    league?.let { FullForm(item = it, goalDiff = it.goals, isHome = true) }
                }

            }
            SmallSpace()
            predictions.teams?.away?.apply {

                Row(modifier = Modifier.fillMaxWidth()) {
                    SmallFlagIcon(
                        modifier = Modifier.size(35.dp),
                        url = logo.toStringOrEmpty(),
                        contentDescription = "Home"
                    )
                    MinSpace()
                    Text(
                        text = name.toStringOrEmpty(),
                        modifier = Modifier.weight(.3f),
                        style = MaterialTheme.typography.titleSmall

                    )
                    league?.let { FullForm(item = it, goalDiff = it.goals, isHome = false) }
                }

            }
        }
    }
}

@Composable
private fun FullForm(
    item: FixturePredictions.Response.Teams.Away.LeaguePrediction,
    goalDiff: FixturePredictions.Response.Teams.Away.LeaguePrediction.Goals?,
    isHome: Boolean = false
) {
    item.fixtures?.apply {
        val points =
            if (isHome) wins?.home.toIntOrDefault() * 3 + draws?.home.toIntOrDefault() else wins?.away.toIntOrDefault() * 3 + draws?.away.toIntOrDefault()

        TableItem(
            modifier = Modifier
                .defaultMinSize(minWidth = 25.dp),
            title = if (isHome) played?.home.toIntOrDefault()
                .toStringOrEmpty() else played?.away.toIntOrDefault().toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier
                .defaultMinSize(minWidth = 25.dp),
            title = if (isHome) wins?.home.toIntOrDefault()
                .toStringOrEmpty() else wins?.away.toIntOrDefault().toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier
                .defaultMinSize(minWidth = 25.dp),
            title = if (isHome) draws?.home.toIntOrDefault()
                .toStringOrEmpty() else draws?.away.toIntOrDefault().toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier
                .defaultMinSize(minWidth = 25.dp),
            title = if (isHome) loses?.home.toIntOrDefault()
                .toStringOrEmpty() else loses?.away.toIntOrDefault().toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier
                .defaultMinSize(minWidth = 35.dp),
            title = if (isHome) item.goals?.forX?.total?.home.toStringOrEmpty().plus("-")
                .plus(item.goals?.against?.total?.home).toStringOrEmpty()
            else item.goals?.forX?.total?.away.toStringOrEmpty().plus("-")
                .plus(item.goals?.against?.total?.away).toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier
                .defaultMinSize(minWidth = 35.dp),
            title = if (isHome) goalDiff?.forX?.total?.home.toIntOrZero()
                .minus(goalDiff?.against?.total?.home.toIntOrZero())
                .toStringOrEmpty() else goalDiff?.forX?.total?.away.toIntOrZero()
                .minus(goalDiff?.against?.total?.away.toIntOrZero()).toStringOrEmpty()
        )

        TableItem(
            modifier = Modifier
                .defaultMinSize(minWidth = 25.dp)
                .padding(end = 5.dp),
            title = points.toStringOrEmpty()
        )
    }
}



