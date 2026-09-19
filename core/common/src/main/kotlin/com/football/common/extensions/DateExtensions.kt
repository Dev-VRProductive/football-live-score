package com.football.common.extensions

import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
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

fun String.toDayDateFormatYear(): String = try {
    val formatter = DateTimeFormatter.ISO_DATE_TIME
    val localDateTime = LocalDateTime.parse(this, formatter)
    // Format to different patterns
    localDateTime.format(DateTimeFormatter.ofPattern("EEE, MMM dd, yyyy", Locale.ENGLISH))
} catch (e: Exception) {
    ""
}

fun Long.toDayDateTimeFormatYear(): String = try {
    val formatter = SimpleDateFormat("EEE, MMM dd, yyyy, hh:mm a", Locale.ENGLISH)
    val date = Date(this * 1000)
    formatter.format(date)
} catch (e: Exception) {
    ""
}

fun String.toDateFormat(): String = try {
    val formatter = DateTimeFormatter.ISO_DATE_TIME
    val localDateTime = LocalDateTime.parse(this, formatter)
    localDateTime.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH))
} catch (e: Exception) {
    ""
}


fun String.toTimeFormat(): String = try {
    val formatter = DateTimeFormatter.ISO_DATE_TIME
    val zonedDateTime = java.time.ZonedDateTime.parse(this, formatter)
    zonedDateTime.format(DateTimeFormatter.ofPattern("hh:mm a"))
} catch (e: Exception) {
    ""
}

fun String.toCustomDateFormat(): String = try {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val date = LocalDate.parse(this, formatter)
    date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
} catch (e: Exception) {
    ""
}

fun String.toKnockoutDisplayDate(): String = try {
    val formatter = java.time.format.DateTimeFormatter.ISO_DATE_TIME
    val zonedDateTime = java.time.ZonedDateTime.parse(this, formatter)
    zonedDateTime.format(
        java.time.format.DateTimeFormatter.ofPattern(
            "EEE, d MMM",
            java.util.Locale.ENGLISH
        )
    )
} catch (e: Exception) {
    ""
}

fun String.toKnockoutDisplayTime(): String = try {
    val formatter = java.time.format.DateTimeFormatter.ISO_DATE_TIME
    val zonedDateTime = java.time.ZonedDateTime.parse(this, formatter)
    zonedDateTime.format(
        java.time.format.DateTimeFormatter.ofPattern(
            "h:mm a",
            java.util.Locale.ENGLISH
        )
    ).lowercase()
} catch (e: Exception) {
    ""
}

fun Long.toKickoffMessage(): String {
    val instant = Instant.ofEpochSecond(this)
    val zonedDateTime = instant.atZone(ZoneId.systemDefault())

    val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")
    val dateFormatter = DateTimeFormatter.ofPattern("dd MMM")

    val time = zonedDateTime.format(timeFormatter)
    val date = zonedDateTime.format(dateFormatter)

    return "Kick-off at $time on $date"
}
