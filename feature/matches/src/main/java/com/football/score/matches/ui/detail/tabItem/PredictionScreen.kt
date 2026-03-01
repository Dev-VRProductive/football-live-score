package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.football.score.matches.ui.detail.tabItem.component.BettingOddsCard
import com.football.score.matches.ui.detail.tabItem.component.MatchInfoCard
import com.football.score.matches.ui.detail.tabItem.component.MatchPollCard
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
    
    val matchDetails by matchDetailViewModel.matchDetails.collectAsStateWithLifecycle()
    val fixture = (matchDetails as? Result.Success)?.data
    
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
                if (schedule.isNullOrEmpty() || schedule.firstOrNull()?.predictions == null) {
                    PredictionsError(onRetry = onRefresh)
                } else {
                    PredictionListing(
                        predictions = schedule,
                        fixture = fixture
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
    predictions: List<FixturePredictions.Response?>?,
    fixture: FixtureDetail.Response?
) {
    Column(modifier = Modifier.fillMaxSize()) {
        predictions?.firstOrNull()?.let { predictions ->
            PredictionsUI(predictions = predictions, fixture = fixture)
        }
    }
}

@Composable
fun PredictionsUI(
    predictions: FixturePredictions.Response,
    fixture: FixtureDetail.Response?,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    val oddsResult by matchDetailViewModel.odds.collectAsStateWithLifecycle()
    var isPollCompleted by rememberSaveable { mutableStateOf(false) }

    LazyColumn {
        item {
            fixture?.fixture?.let {
                MatchInfoCard(fixtureInfo = it)
            }
        }
        item {
            fixture?.fixture?.let { fixtureInfo ->
                MatchPollCard(
                    fixtureInfo = fixtureInfo,
                    homeTeam = fixture.teams?.home,
                    awayTeam = fixture.teams?.away,
                    percentages = predictions.predictions?.percent,
                    modifier = Modifier.padding(bottom = 8.dp),
                    onVotedOrSkipped = { isPollCompleted = true }
                )
            }
        }
        item {
            if (oddsResult is Result.Success) {
                val odds = (oddsResult as Result.Success).data
                BettingOddsCard(odds = odds)
            }
        }
        
        if (isPollCompleted) {
            item {
                predictions.predictions?.let { winnerPreds ->
                    WinnerPredictions(
                        winnerPreds,
                        fixture,
                        onShareClick = { matchDetailViewModel.logSharePrediction() })
                }
            }
        }
        
        item {
            Last5Matches(predictions)
        }

        predictions.comparison?.let { comparison ->
            item {
                TeamComparison(comparison)
            }
        }

        predictions.h2h?.let { h2hList ->
            if (h2hList.isNotEmpty()) {
                item {
                    H2HHistory(h2hList)
                }
            }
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
                .padding(bottom = 16.dp)
        ) {
            // Header Row: Title, Icon, and Share
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.fx_winner_predictor),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_predictor),
                    tint = MaterialTheme.colorScheme.primary,
                    contentDescription = stringResource(id = R.string.predictions),
                    modifier = Modifier.size(24.dp)
                )
                
                Spacer(modifier = Modifier.weight(1f))

                val context = androidx.compose.ui.platform.LocalContext.current
                androidx.compose.material3.IconButton(
                    modifier = Modifier.size(24.dp),
                    onClick = {
                        onShareClick()
                        val home = fixtureEventsResult?.teams?.home?.name ?: "Home"
                        val away = fixtureEventsResult?.teams?.away?.name ?: "Away"
                        val shareText = "⚽ Match Prediction: $home vs $away\n" +
                                "Home Win: ${predictions.percent?.home ?: "0%"}\n" +
                                "Draw: ${predictions.percent?.draw ?: "0%"}\n" +
                                "Away Win: ${predictions.percent?.away ?: "0%"}\n\n" +
                                "Check full stats on Format11: https://play.google.com/store/apps/details?id=${context.packageName}"

                        val sendIntent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        val shareIntent =
                            android.content.Intent.createChooser(sendIntent, "Share Prediction")
                        context.startActivity(shareIntent)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = stringResource(R.string.share_prediction),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Prediction Items Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home Team
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    SmallTeamIcon(
                        url = fixtureEventsResult?.teams?.home?.logo.toStringOrEmpty(),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = predictions.percent?.home.toStringOrEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // Draw
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_matches),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                        contentDescription = null,
                        modifier = Modifier.size(42.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Draw ${predictions.percent?.draw}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                // Away Team
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    SmallTeamIcon(
                        url = fixtureEventsResult?.teams?.away?.logo.toStringOrEmpty(),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = predictions.percent?.away.toStringOrEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Goals and Advice Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Goal Predictions
                Column(modifier = Modifier.weight(1.2f)) {
                    Row(
                        modifier = Modifier.height(24.dp), // Fixed height to align with Advice header
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.goal),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.goal_predictions),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    R.string.home_goals,
                                    predictions.goals?.home.toStringOrHypen()
                                ),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    R.string.away_goals,
                                    predictions.goals?.away.toStringOrHypen()
                                ),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Advice
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.height(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.advice),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${predictions.advice}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.1f
                    )
                }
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_matches),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Timber.e("LastMatches: ${totalMatches}")
                    SmallSpace()
                    Text(text = stringResource(id = R.string.last_n_matches,totalMatches.toStringOrEmpty()))
                }
                SmallSpace()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SmallFlagIcon(
                        url = predictions.teams?.home?.logo.toStringOrEmpty(),
                        contentDescription = stringResource(R.string.home),
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = predictions.teams?.home?.name.toStringOrEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        val forms = predictions.teams?.home?.league?.form?.toCharArray()
                        forms?.take(5)?.forEach {
                            Last5MatchItem(it)
                        }
                    }
                }
                MinSpace()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SmallFlagIcon(
                        url = predictions.teams?.away?.logo.toStringOrEmpty(),
                        contentDescription = stringResource(R.string.away),
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = predictions.teams?.away?.name.toStringOrEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)

                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallFlagIcon(
                    url = predictions.league?.logo.toStringOrEmpty(),
                    contentDescription = stringResource(R.string.league),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = predictions.league?.name.toStringOrEmpty(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderItem(title = "PL", modifier = Modifier.width(28.dp))
                HeaderItem(title = "W", modifier = Modifier.width(24.dp))
                HeaderItem(title = "D", modifier = Modifier.width(24.dp))
                HeaderItem(title = "L", modifier = Modifier.width(24.dp))
                HeaderItem(title = "+/-", modifier = Modifier.width(45.dp))
                HeaderItem(title = "GD", modifier = Modifier.width(28.dp))
                HeaderItem(title = "PTS", modifier = Modifier.width(28.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            
            predictions.teams?.home?.apply {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmallTeamIcon(
                        modifier = Modifier.size(28.dp),
                        url = logo.toStringOrEmpty(),
                        contentDescription = stringResource(R.string.home)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = name.toStringOrEmpty(),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    league?.let { FullForm(item = it, goalDiff = it.goals, isHome = true) }
                }

            }
            Spacer(modifier = Modifier.height(10.dp))
            predictions.teams?.away?.apply {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmallTeamIcon(
                        modifier = Modifier.size(28.dp),
                        url = logo.toStringOrEmpty(),
                        contentDescription = stringResource(R.string.away)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = name.toStringOrEmpty(),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
            modifier = Modifier.width(28.dp),
            title = if (isHome) played?.home.toIntOrDefault().toStringOrEmpty() else played?.away.toIntOrDefault().toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier.width(24.dp),
            title = if (isHome) wins?.home.toIntOrDefault().toStringOrEmpty() else wins?.away.toIntOrDefault().toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier.width(24.dp),
            title = if (isHome) draws?.home.toIntOrDefault().toStringOrEmpty() else draws?.away.toIntOrDefault().toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier.width(24.dp),
            title = if (isHome) loses?.home.toIntOrDefault().toStringOrEmpty() else loses?.away.toIntOrDefault().toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier.width(45.dp),
            title = if (isHome) item.goals?.forX?.total?.home.toStringOrEmpty().plus("-")
                .plus(item.goals?.against?.total?.home).toStringOrEmpty()
            else item.goals?.forX?.total?.away.toStringOrEmpty().plus("-")
                .plus(item.goals?.against?.total?.away).toStringOrEmpty()
        )
        TableItem(
            modifier = Modifier.width(28.dp),
            title = if (isHome) goalDiff?.forX?.total?.home.toIntOrZero()
                .minus(goalDiff?.against?.total?.home.toIntOrZero())
                .toStringOrEmpty() else goalDiff?.forX?.total?.away.toIntOrZero()
                .minus(goalDiff?.against?.total?.away.toIntOrZero()).toStringOrEmpty()
        )

        TableItem(
            modifier = Modifier.width(28.dp),
            title = points.toStringOrEmpty()
        )
    }
}

@Composable
fun TeamComparison(
    comparison: FixturePredictions.Response.Comparison
) {
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(id = R.string.team_comparison),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))

            ComparisonRow(stringResource(R.string.attack), comparison.att?.home, comparison.att?.away)
            ComparisonRow(stringResource(R.string.defense), comparison.def?.home, comparison.def?.away)
            ComparisonRow(stringResource(R.string.form), comparison.form?.home, comparison.form?.away)
            ComparisonRow(stringResource(R.string.goals), comparison.goals?.home, comparison.goals?.away)
            ComparisonRow(stringResource(R.string.h2h), comparison.h2h?.home, comparison.h2h?.away)
            ComparisonRow(stringResource(R.string.overall), comparison.total?.home, comparison.total?.away)
        }
    }
}

@Composable
private fun ComparisonRow(label: String, homeValue: String?, awayValue: String?) {
    val homePref = homeValue?.replace("%", "")?.toFloatOrNull() ?: 0f
    val awayPref = awayValue?.replace("%", "")?.toFloatOrNull() ?: 0f
    val total = if (homePref + awayPref == 0f) 1f else homePref + awayPref
    val homeWeight = homePref / total
    
    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = homeValue ?: "0%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = awayValue ?: "0%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.outlineVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(if (homeWeight > 0f) homeWeight else 0.001f)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(if (1f - homeWeight > 0f) 1f - homeWeight else 0.001f)
                    .background(MaterialTheme.colorScheme.secondary)
            )
        }
    }
}

@Composable
fun H2HHistory(h2hList: List<FixturePredictions.Response.H2h?>) {
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.h2h_history),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            
            h2hList.take(5).forEachIndexed { index, h2h ->
                h2h?.let {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = it.league?.name.toStringOrEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(80.dp)
                        )
                        
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Text(
                                text = it.teams?.home?.name.toStringOrEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                            
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                val homeScore = it.goals?.home ?: it.score?.fulltime?.home ?: 0
                                val awayScore = it.goals?.away ?: it.score?.fulltime?.away ?: 0
                                Text(
                                    text = "$homeScore - $awayScore",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }

                            Text(
                                text = it.teams?.away?.name.toStringOrEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (index < h2hList.take(5).size - 1) {
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}



