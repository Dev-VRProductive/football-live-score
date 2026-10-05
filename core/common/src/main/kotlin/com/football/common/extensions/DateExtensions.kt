package com.football.common.extensions

import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

fun LocalDate.formatDate(pattern: String): String = try {
    val formatter =
        DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH) // Customize the format pattern
    this.format(formatter)
} catch (e: Exception) {
    ""
}

fun Long.formatTimeStamp(): String = try {
    val formatter = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
    val date = Date(this * 1000)
    formatter.format(date)
} catch (e: Exception) {
    ""
}

fun Long.isTimestampToday(): Boolean {
    // Convert the timestamp to a LocalDate
    val timestampDate = Instant.ofEpochSecond(this)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()

    // Get today's date
    val today = LocalDate.now(ZoneId.systemDefault())

    // Compare the two dates
    return timestampDate == today
}

// API dates carry the offset of whatever timezone the request sent (UTC when none), so
// convert to the device zone before formatting or kickoff times differ between screens.
private fun String.toDeviceDateTime(): ZonedDateTime? = runCatching {
    ZonedDateTime.parse(this, DateTimeFormatter.ISO_DATE_TIME)
        .withZoneSameInstant(ZoneId.systemDefault())
}.recoverCatching {
    LocalDateTime.parse(this, DateTimeFormatter.ISO_DATE_TIME).atZone(ZoneId.systemDefault())
}.getOrNull()

private fun String.formatInDeviceZone(formatter: DateTimeFormatter): String =
    runCatching { toDeviceDateTime()?.format(formatter) }.getOrNull().orEmpty()

fun String.toDayDateFormatYear(): String =
    formatInDeviceZone(DateTimeFormatter.ofPattern("EEE, MMM dd, yyyy", Locale.ENGLISH))

fun Long.toDayDateTimeFormatYear(): String = try {
    val formatter = SimpleDateFormat("EEE, MMM dd, yyyy, hh:mm a", Locale.ENGLISH)
    val date = Date(this * 1000)
    formatter.format(date)
} catch (e: Exception) {
    ""
}

fun String.toDateFormat(): String =
    formatInDeviceZone(DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH))

fun String.toTimeFormat(): String = formatInDeviceZone(DateTimeFormatter.ofPattern("hh:mm a"))

fun String.toCustomDateFormat(): String = try {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val date = LocalDate.parse(this, formatter)
    date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
} catch (e: Exception) {
    ""
}

fun String.toKnockoutDisplayDate(): String =
    formatInDeviceZone(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH))

fun String.toKnockoutDisplayTime(): String =
    formatInDeviceZone(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)).lowercase()

fun Long.toKickoffMessage(): String {
    val instant = Instant.ofEpochSecond(this)
    val zonedDateTime = instant.atZone(ZoneId.systemDefault())

    val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")
    val dateFormatter = DateTimeFormatter.ofPattern("dd MMM")

    val time = zonedDateTime.format(timeFormatter)
    val date = zonedDateTime.format(dateFormatter)

    return "Kick-off at $time on $date"
}
