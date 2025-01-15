package com.football.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.unit.sp
import com.football.common.extensions.formatTimeStamp
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

@Composable
fun TimerWithFutureTimestamp(modifier: Modifier,futureTimestamp: Long,timeZone:String) {
    // Get the current system time
    var remainingTime by remember { mutableStateOf(getTimeDifference(futureTimestamp,timeZone)) }

    // Timer that updates every second
    LaunchedEffect(Unit) {
        // Keep updating the remaining time every second
        while (remainingTime != "") {
            remainingTime = getTimeDifference(futureTimestamp,timeZone)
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
            text = futureTimestamp.formatTimeStamp().lowercase(),
            fontSize = 30.sp,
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

fun getTimeDifference(futureTimestamp: Long,timeZone:String): String {
    val futureInstant = Instant.ofEpochSecond(futureTimestamp)
    val currentTimeZone = ZoneId.systemDefault()
    val currentInstant = ZonedDateTime.now(currentTimeZone).toInstant()

    val eventZoneId = ZoneId.of(timeZone)
    val eventTime = futureInstant.atZone(eventZoneId)

    val duration = Duration.between(currentInstant,eventTime.toInstant())

    if (duration.isNegative) {
        return ""
    }

    val hours = duration.toHours()
    val minutes = duration.toMinutes() % 60
    val seconds = duration.seconds % 60

    // Format the difference
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}
