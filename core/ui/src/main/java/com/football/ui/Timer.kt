package com.football.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.football.common.extensions.formatTimeStamp
import designsystem.component.MinSpace
import designsystem.theme.FootballTheme
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

@Composable
fun TimerWithFutureTimestamp(modifier: Modifier, futureTimestamp: Long, timeZone: String) {
    // Get the current system time
    var remainingTime by remember { mutableStateOf(getTimeDifference(futureTimestamp, timeZone)) }

    // Timer that updates every second
    LaunchedEffect(Unit) {
        // Keep updating the remaining time every second
        while (remainingTime != "") {
            remainingTime = getTimeDifference(futureTimestamp, timeZone)
            kotlinx.coroutines.delay(1000)  // Update every second
        }
    }

    // UI to display the remaining time
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = futureTimestamp.formatTimeStamp(),
            fontWeight = FontWeight.Light,
            color = Color.White,
            textAlign = TextAlign.Center

        )
        MinSpace()
        Text(
            text = remainingTime,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )

    }
}

fun getTimeDifference(futureTimestamp: Long, timeZone: String): String {
    val futureInstant = Instant.ofEpochSecond(futureTimestamp)
    val currentTimeZone = ZoneId.systemDefault()
    val currentInstant = ZonedDateTime.now(currentTimeZone).toInstant()

    val eventZoneId = ZoneId.of(timeZone)
    val eventTime = futureInstant.atZone(eventZoneId)

    val duration = Duration.between(currentInstant, eventTime.toInstant())

    if (duration.isNegative) {
        return ""
    }

    val hours = duration.toHours()
    val minutes = duration.toMinutes() % 60
    val seconds = duration.seconds % 60

    // Format the difference
    return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "TimerCountdown (Light)", showBackground = true)
@Preview(
    name = "TimerCountdown (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun TimerWithFutureTimestampPreview() {
    FootballTheme {
        Surface {
            Column(
                modifier = Modifier,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "20:00",
                    fontWeight = FontWeight.Light,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                MinSpace()
                Text(
                    text = "01:30:00",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

