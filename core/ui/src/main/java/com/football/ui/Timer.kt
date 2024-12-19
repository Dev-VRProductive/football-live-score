package com.football.ui

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.football.common.extensions.formatTimeStamp
import com.football.common.extensions.toStringOrEmpty
import designsystem.component.Space
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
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
            text = remainingTime,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Space()
        Text(
            text = futureTimestamp.formatTimeStamp().lowercase(),
            fontSize = 18.sp,
            fontWeight = FontWeight.Light
        )
       /* if (timeLeftInMillis > 0) {
            Text(
                text = futureTimeInMillis.formatTimeStamp().lowercase(),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.padding(5.dp))
            Text(
                text = String.format("%02d:%02d:%02d", hours, minutes, seconds),
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )
        } else {
            Text(
                text = "Time's up!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Red
            )
        }*/
    }
}

fun getTimeDifference(futureTimestamp: Long,timeZone:String): String {
    // Convert the future timestamp to LocalDateTime
    val futureInstant = Instant.ofEpochSecond(futureTimestamp)
    Log.e("getTimeDifference: ",ZoneId.systemDefault().id )
    // Get the current time in the system's default time zone
    val currentTimeZone = ZoneId.systemDefault()
    val currentInstant = ZonedDateTime.now(currentTimeZone).toInstant()

    // Convert the future timestamp to the event's time zone
    val eventZoneId = ZoneId.of(timeZone)
    val eventTime = futureInstant.atZone(eventZoneId)

    // Calculate the difference between the current time and the event time
    val duration = Duration.between(currentInstant,eventTime.toInstant())

    // If the duration is negative, the timestamp is in the past
    if (duration.isNegative) {
        return ""
    }

    // Extract hours, minutes, and seconds
    val hours = duration.toHours()
    val minutes = duration.toMinutes() % 60
    val seconds = duration.seconds % 60

    // Format the difference
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}
