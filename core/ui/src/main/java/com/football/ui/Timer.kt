package com.football.ui

import android.graphics.Typeface
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

// Condensed bold digits read like a scoreboard; the app's bundled fonts have no real bold weight.
private val ScoreboardFont = FontFamily(Typeface.create("sans-serif-condensed", Typeface.BOLD))

@Composable
fun TimerWithFutureTimestamp(modifier: Modifier, futureTimestamp: Long, timeZone: String) {
    var remainingTime by remember { mutableStateOf(getTimeDifference(futureTimestamp, timeZone)) }

    LaunchedEffect(Unit) {
        while (remainingTime != "") {
            remainingTime = getTimeDifference(futureTimestamp, timeZone)
            kotlinx.coroutines.delay(1000.milliseconds)
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (remainingTime.isNotEmpty()) {
            Text(
                text = remainingTime,
                fontFamily = ScoreboardFont,
                fontSize = 18.sp,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }
        KickoffTime(futureTimestamp)
    }
}

/** Kickoff time in large type, following the device's 12/24-hour setting. */
@Composable
fun KickoffTime(timestamp: Long, modifier: Modifier = Modifier) {
    val is24Hour = DateFormat.is24HourFormat(LocalContext.current)
    val kickoff = remember(timestamp) {
        Instant.ofEpochSecond(timestamp).atZone(ZoneId.systemDefault())
    }
    Row(modifier = modifier) {
        Text(
            text = kickoff.format(DateTimeFormatter.ofPattern(if (is24Hour) "HH:mm" else "h:mm")),
            modifier = Modifier.alignByBaseline(),
            fontFamily = ScoreboardFont,
            fontSize = 44.sp,
            lineHeight = 48.sp,
            color = Color.White
        )
        if (!is24Hour) {
            Text(
                text = kickoff.format(DateTimeFormatter.ofPattern("a")),
                modifier = Modifier
                    .alignByBaseline()
                    .padding(start = 3.dp),
                fontFamily = ScoreboardFont,
                fontSize = 16.sp,
                color = Color.White
            )
        }
    }
}

/** Short kickoff date in the device's language and order, e.g. "Sat, 3 Oct". */
fun Long.toKickoffDate(): String {
    val pattern = DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEdMMM")
    return Instant.ofEpochSecond(this).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern(pattern))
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

@Preview(name = "TimerCountdown", showBackground = true)
@Composable
fun TimerWithFutureTimestampPreview() {
    Column(
        modifier = Modifier
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "10:57:28",
            fontFamily = ScoreboardFont,
            fontSize = 18.sp,
            color = Color.White.copy(alpha = 0.85f)
        )
        KickoffTime(timestamp = 1_790_000_000L)
    }
}
