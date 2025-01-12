package com.football.ui

import android.graphics.drawable.Icon
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.ErrorOutline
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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.football.common.R

@Composable
@DevicePreviews
fun Error(modifier: Modifier = Modifier, errorType: ErrorType = ErrorType.COMMON, message: String? = null) {

    Box(modifier) {
        Image(
            painterResource(id = R.drawable.ic_no_result),
            contentDescription = "Error",
            modifier = Modifier
                .size(100.dp).align(Alignment.Center)

        )
        Text(
            text =if (message!= null) message else stringResource(id = errorType.message),
            modifier = Modifier.width(90.dp).align(Alignment.Center)

        )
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
    COMMON(Icons.Default.SportsBaseball, R.string.something_went_wrong),
    PLAYER(Icons.Default.SportsFootball, R.string.no_players_found),
    SQUADS(Icons.Default.People, R.string.no_squad_found),
    TRANSFERS(Icons.Default.Moving, R.string.no_transfer_found),
    FOLLOWING(Icons.Default.Stars, R.string.nothing_following),
    NoResult(Icons.Default.Search, R.string.no_result_found_for),
    NoTeamsFound(Icons.Default.Search, R.string.no_team_found),
}



