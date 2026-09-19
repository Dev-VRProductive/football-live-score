package com.football.score.matches.ui.detail.tabItem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.football.common.extensions.toStringOrEmpty
import com.football.model.Odds
import designsystem.F11Card

@Composable
fun BettingOddsCard(
    odds: Odds,
    modifier: Modifier = Modifier
) {
    val response = odds.response?.firstOrNull() ?: return

    // Find the first bookmaker that has Match Winner (ID 1) odds
    var matchWinnerBet: Odds.Response.Bookmaker.Bet? = null
    var foundBookmaker: Odds.Response.Bookmaker? = null

    response.bookmakers?.filterNotNull()?.forEach { bookmaker ->
        if (matchWinnerBet == null) {
            val bet = bookmaker.bets?.find { it?.id == 1 }
                ?: bookmaker.bets?.find { it?.name?.lowercase()?.contains("match winner") == true }
            if (bet != null && (bet.values?.size ?: 0) >= 3) {
                matchWinnerBet = bet
                foundBookmaker = bookmaker
            }
        }
    }

    val bookmaker = foundBookmaker ?: return
    val bet = matchWinnerBet ?: return
    val values = bet.values?.filterNotNull() ?: return

    // Robust value matching for Home, Draw, Away
    val homeValue = values.find {
        val v = it.value?.lowercase() ?: ""
        v == "home" || v == "1"
    }
    val drawValue = values.find {
        val v = it.value?.lowercase() ?: ""
        v == "draw" || v == "x" || v == "n"
    }
    val awayValue = values.find {
        val v = it.value?.lowercase() ?: ""
        v == "away" || v == "2"
    }

    val sortedValues = listOfNotNull(homeValue, drawValue, awayValue)

    if (sortedValues.size < 3) return

    F11Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Bookmaker info
            Text(
                text = bookmaker.name.toStringOrEmpty().uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                modifier = Modifier.weight(1.2f)
            )

            // Odds values (1, X, 2)
            Row(
                modifier = Modifier.weight(2.8f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                sortedValues.forEachIndexed { index, value ->
                    val label = when (index) {
                        0 -> "1"
                        1 -> "X"
                        2 -> "2"
                        else -> ""
                    }
                    OddItem(
                        label = label,
                        odd = value.odd.toStringOrEmpty(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun OddItem(
    label: String,
    odd: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.padding(end = 6.dp)
            )
            Text(
                text = odd,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}
