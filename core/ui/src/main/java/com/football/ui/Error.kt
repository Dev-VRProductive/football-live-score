package com.football.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.LineAxis
import androidx.compose.material.icons.filled.Moving
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonalInjury
import androidx.compose.material.icons.filled.ReadMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.SportsFootball
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.NoInternetException
import designsystem.component.MinSpace
import designsystem.component.Space
import designsystem.component.SplitHubButton

@Composable
@DevicePreviews
fun Error(
    modifier: Modifier = Modifier,
    errorType: ErrorType = ErrorType.COMMON,
    message: String? = null,
    throwable: Throwable? = Exception(),
    onRetry: () -> Unit = {}
) {

    when (throwable) {
        is NoInternetException -> {
            NoInternetError(onRetry = onRetry)
        }

        else -> {
            Column(modifier) {
                Image(
                    painterResource(id = R.drawable.ic_venue_icon),
                    contentDescription = "Error",
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.CenterHorizontally),
                    colorFilter = ColorFilter.tint(Color(0xFFBBC2B7))

                )
                val annotatedString = buildAnnotatedString {
                    append(
                        HtmlCompat.fromHtml(
                            message.toStringOrEmpty(),
                            HtmlCompat.FROM_HTML_MODE_LEGACY
                        )
                    )
                }

                if (message != null) {
                    Text(
                        text = annotatedString,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        textAlign = TextAlign.Center,
                        color = Color(0xFFBBC2B7),
                        style = TextStyle(fontWeight = FontWeight.Light)

                    )
                } else {
                    Text(
                        text = stringResource(id = errorType.message),
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        textAlign = TextAlign.Center,
                        color = Color(0xFFBBC2B7),
                        style = TextStyle(fontWeight = FontWeight.ExtraLight)


                    )

                }
            }

        }
    }
}

@Composable
@DevicePreviews
fun ItemError(
    modifier: Modifier = Modifier,
    type: String? = null,
    item: String = "",
    throwable: Throwable? = Exception(),
    onRetry: () -> Unit = {}

) {
    when (throwable) {
        is NoInternetException -> {
            NoInternetError(onRetry = onRetry)
        }

        else -> {
            Column(modifier) {
                Image(
                    painterResource(id = R.drawable.ic_venue_icon),
                    contentDescription = "Error",
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.CenterHorizontally),
                    colorFilter = ColorFilter.tint(Color.Gray)

                )
                val annotatedString = buildAnnotatedString {
                    append(
                        HtmlCompat.fromHtml(
                            stringResource(
                                R.string.no_item_available_for_this_item,
                                item.toStringOrEmpty()
                            ), HtmlCompat.FROM_HTML_MODE_LEGACY
                        )
                    )
                        .append("\n ${stringResource(R.string.for_this, type.toStringOrEmpty())}")

                }

                Text(
                    text = annotatedString,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    textAlign = TextAlign.Center,
                    style = TextStyle(fontWeight = FontWeight.Light),
                    color = Color.Gray

                )
            }
        }
    }
}

@Composable
@DevicePreviews
fun NoInternetError(
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {}
) {

    Column(modifier) {
        Image(
            painterResource(id = R.drawable.ic_no_internet),
            contentDescription = "Error",
            modifier = Modifier
                .size(100.dp)
                .align(Alignment.CenterHorizontally),
            colorFilter = ColorFilter.tint(Color.Gray)

        )
        Space()
        Text(
            text = stringResource(R.string.whoops),
            modifier = Modifier
                .width(250.dp)
                .align(Alignment.CenterHorizontally),
            textAlign = TextAlign.Center,
            style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp),
            color = Color.Gray

        )
        MinSpace()

        Text(
            text = stringResource(R.string.no_internet_message),
            modifier = Modifier
                .width(250.dp)
                .align(Alignment.CenterHorizontally),
            textAlign = TextAlign.Center,
            style = TextStyle(fontWeight = FontWeight.Light),
            color = Color.Gray

        )
        MinSpace()
        SplitHubButton(modifier = Modifier.align(Alignment.CenterHorizontally), content = {
            Text(stringResource(R.string.try_again))
        }, onClick = onRetry)
    }
}

enum class ErrorType(val icon: ImageVector, val message: Int) {
    COMMENTARY(Icons.Default.ChatBubbleOutline, R.string.no_commentary_found),
    PREDICTION(Icons.Default.ReadMore, R.string.no_predictions_found),
    STATS(Icons.Default.AccountTree, R.string.no_stats_found),
    TABLES(Icons.Default.TableChart, R.string.no_table_found),
    LINEUP(Icons.Default.LineAxis, R.string.no_lineup_found),
    H2H(Icons.Default.SportsFootball, R.string.no_h2h_found),
    INJURY(Icons.Default.PersonalInjury, R.string.no_injury_found),
    MATCHES(Icons.Default.SportsFootball, R.string.no_matches_found),
    LIVE_MATCHES(Icons.Default.SportsFootball, R.string.no_live_matches_found),
    COMMON(Icons.Default.SportsBaseball, R.string.something_went_wrong),
    PLAYER(Icons.Default.SportsFootball, R.string.no_players_found),
    SQUADS(Icons.Default.People, R.string.no_squad_found),
    TRANSFERS(Icons.Default.Moving, R.string.no_transfer_found),
    FOLLOWING(Icons.Default.Stars, R.string.nothing_fav),
    NoResult(Icons.Default.Search, R.string.no_result_found_for),
    NoTeamsFound(Icons.Default.Search, R.string.no_team_found),
}



