package com.football.score.matches.ui.detail.tabItem

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.standingFormColor
import com.football.common.extensions.toDayDateTimeFormatYear
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toIntOrZero
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toStringOrHypen
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.FixturePredictions
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.score.matches.ui.list.ShimmerLoading
import com.football.ui.HeaderItem
import com.football.ui.ItemError
import com.football.ui.TableItem
import designsystem.component.CommonPullToRefresh
import designsystem.component.MinSpace
import designsystem.component.SmallFlagIcon
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun PredictionScreen(
    modifier: Modifier = Modifier,
    fixtureId: String,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }

    var fixturePredictionsResult by remember { mutableStateOf<Result<FixturePredictions>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchDetailViewModel.getPredictions(fixtureId).collectLatest {
                fixturePredictionsResult = it
                delay(1000)
                isRefreshing = false
            }
        }
    }
    matchDetailViewModel.logEvent(AnalyticsEvent.TabName.PREDICTIONS)


    LaunchedEffect(fixtureId) {
        matchDetailViewModel.getPredictions(fixtureId).collectLatest {
            fixturePredictionsResult = it
        }

    }
    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {

        when (fixturePredictionsResult) {
            is Result.Error -> {
                PredictionsError()
            }

            is Result.Success -> {
                val schedule = (fixturePredictionsResult as Result.Success).data.response
                if (schedule?.isEmpty() == true) {
                    PredictionsError()
                } else {
                    PredictionListing(predictions = (fixturePredictionsResult as Result.Success).data.response)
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
fun PredictionLoading(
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
        items(3) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = colors,
                            startX = translateX,
                            endX = translateX + 500f
                        ),RoundedCornerShape(4.dp)
                    )
            )
            MinSpace()
        }
    }
}
@Composable
private fun PredictionsError() {
    ItemError(
        type = stringResource(R.string.match),
        item = stringResource(R.string.predictions)
    )
}

@Composable
fun PredictionListing(
    modifier: Modifier = Modifier, predictions: List<FixturePredictions.Response?>?
) {
    Column(modifier = Modifier.fillMaxSize()) {
        predictions?.firstOrNull {
            it?.let { predictions ->
                PredictionsUI(predictions = predictions)
            }
            true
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
            predictions.predictions?.let { WinnerPredictions(it, fixtureEventsResult) }
        }
        item {
            Last5Matches(predictions)
        }

        /*  item {
              fixtureEventsResult?.let {
                  MatchDetailItem(h2h = it)
              }
          }*/

        item {
            PredictionLeagueStats(predictions, fixtureEventsResult)
        }

    }
}

@Composable
private fun WinnerPredictions(
    predictions: FixturePredictions.Response.Predictions,
    fixtureEventsResult: FixtureDetail.Response?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Winner Section
            Row(
                Modifier.align(Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {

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
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                Column(
                    Modifier.weight(10f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_matches),
                        tint = MaterialTheme.colorScheme.primary,
                        contentDescription = null,
                        modifier = Modifier.size(30.dp)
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
}

@Composable
fun MatchDetailItem(modifier: Modifier = Modifier, h2h: FixtureDetail.Response) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row {
                Icon(Icons.Filled.CalendarToday, contentDescription = "")
                SmallSpace()
                Text(
                    text = h2h.fixture?.timestamp?.toDayDateTimeFormatYear().toStringOrEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            MinSpace()

            Row {
                SmallTeamIcon(
                    url = h2h.league?.logo.toStringOrEmpty(),
                    modifier = Modifier.size(25.dp)
                )
                SmallSpace()
                Text(
                    text = "${h2h.league?.name.toStringOrEmpty()}-${h2h.league?.round.toStringOrEmpty()}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            MinSpace()

            Row {
                Image(
                    painter = painterResource(R.drawable.ic_venue_icon),
                    modifier = Modifier.size(25.dp),
                    contentDescription = ""
                )
                SmallSpace()
                Text(
                    text = "${h2h.fixture?.venue?.name.toStringOrEmpty()},${h2h.fixture?.venue?.city.toStringOrEmpty()}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

    }
}

@Composable
fun Last5Matches(
    predictions: FixturePredictions.Response
) {
    predictions.teams?.home?.league?.form?.let {
        Card(
            Modifier
                .fillMaxWidth()
                .padding(8.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row {
                    Icon(
                        painter = painterResource(R.drawable.ic_matches),
                        contentDescription = null
                    )
                    SmallSpace()
                    Text(text = stringResource(id = R.string.last_n_matches))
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
                        modifier = Modifier.weight(0.6f)
                    )
                    Row(modifier = Modifier.weight(0.3f),horizontalArrangement = Arrangement.End ) {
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
                        modifier = Modifier.weight(0.6f)

                    )
                    Row(modifier = Modifier.weight(0.3f),horizontalArrangement = Arrangement.End ) {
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
    Card(
        Modifier
            .size(20.dp)
            .align(Alignment.CenterVertically),
        shape = CircleShape,
        colors = CardDefaults.cardColors(containerColor = ch.standingFormColor())
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = ch.toString(),
                modifier = Modifier.align(Alignment.Center),
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
        }
    }
    Spacer(modifier = Modifier.size(8.dp))
}

@Composable
fun PredictionLeagueStats(
    predictions: FixturePredictions.Response, fixtureEventsResult: FixtureDetail.Response?
) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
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
                    Text(
                        text = stringResource(id = R.string.position),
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
                        logo.toStringOrEmpty(),
                        contentDescription = "Home"
                    )
                    MinSpace()
                    Text(
                        text = name.toStringOrEmpty(),
                        modifier = Modifier.weight(.3f),
                        style = MaterialTheme.typography.titleSmall

                    )
                    league?.let { FullForm(item = it, it.goals, true) }
                }

            }
            SmallSpace()
            predictions.teams?.away?.apply {

                Row(modifier = Modifier.fillMaxWidth()) {
                    SmallFlagIcon(
                        modifier = Modifier.size(35.dp),
                        logo.toStringOrEmpty(),
                        contentDescription = "Home"
                    )
                    MinSpace()
                    Text(
                        text = name.toStringOrEmpty(),
                        modifier = Modifier.weight(.3f),
                        style = MaterialTheme.typography.titleSmall

                    )
                    league?.let { FullForm(item = it, it.goals, false) }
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
            if (isHome) played?.home.toIntOrDefault()
                .toStringOrEmpty() else played?.away.toIntOrDefault().toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier
                .defaultMinSize(minWidth = 25.dp),
            if (isHome) wins?.home.toIntOrDefault()
                .toStringOrEmpty() else wins?.away.toIntOrDefault().toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier
                .defaultMinSize(minWidth = 25.dp),
            if (isHome) draws?.home.toIntOrDefault()
                .toStringOrEmpty() else draws?.away.toIntOrDefault().toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier
                .defaultMinSize(minWidth = 25.dp),
            if (isHome) loses?.home.toIntOrDefault()
                .toStringOrEmpty() else loses?.away.toIntOrDefault().toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier
                .defaultMinSize(minWidth = 35.dp),
            if (isHome) item.goals?.forX?.total?.home.toStringOrEmpty().plus("-")
                .plus(item.goals?.against?.total?.home).toStringOrEmpty()
            else item.goals?.forX?.total?.away.toStringOrEmpty().plus("-")
                .plus(item.goals?.against?.total?.away).toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier
                .defaultMinSize(minWidth = 35.dp),
            if (isHome) goalDiff?.forX?.total?.home.toIntOrZero()
                .minus(goalDiff?.against?.total?.home.toIntOrZero())
                .toStringOrEmpty() else goalDiff?.forX?.total?.away.toIntOrZero()
                .minus(goalDiff?.against?.total?.away.toIntOrZero()).toStringOrEmpty()
        )

        TableItem(
            modifier = Modifier
                .defaultMinSize(minWidth = 25.dp)
                .padding(end = 5.dp),
            points.toStringOrEmpty()
        )
    }
}



