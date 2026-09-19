package com.football.common.extensions

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.Color
import com.football.model.FixtureDetail
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.serialization.json.Json
import java.util.Locale

val json = Json { ignoreUnknownKeys = true }

fun Any?.toStringOrEmpty() = this?.toString() ?: ""
fun Any?.toStringOrHypen() = this?.toString() ?: " - "


fun String?.toFormattedRatingOrHyphen(): String {
    return this?.toFloatOrNull()?.let { String.format(Locale.US, "%.2f", it) } ?: "-"
}

fun String.isNumericRegex(): Boolean {
    val regex = "-?\\d+(\\.\\d+)?".toRegex()
    return matches(regex)
}

fun Char.standingFormColor(): Color {
    return when (this) {
        'W' -> GreenColor
        'L' -> RedColor
        else -> DrawColor
    }
}

inline fun <reified A> String.fromJson(): A {
    return json.decodeFromString(this)
}

inline fun <reified A> A.toJson(): String {
    return json.encodeToString(this)
}

fun String?.defaultPersonColor(fallback: String = "ffffff"): String =
    this?.takeIf { it.isNotBlank() } ?: fallback

fun String.shouldShowEventsTab(): Boolean {
    return this in listOf(
        "1H", "HT", "2H", "ET", "P", "BT", "LIVE", // Live statuses
        "FT", "AET", "PEN"               // Completed statuses
    )
}

fun liveMatches(): String {
    return "1H-HT-2H-ET-P-BT-SUSP-INT-LIVE"
}

fun liveMatchesShortTags(): List<String> {
    return listOf("1H", "HT", "2H", "ET", "P", "BT", "SUSP", "INT", "LIVE")
}

fun String.canShowElapsedTime(): Boolean {
    return this in liveMatchesShortTags()
}

fun String.shouldShowPredictionsTab(): Boolean {
    return this == "NS" || this in listOf(
        "1H",
        "HT",
        "2H",
        "ET",
        "P",
        "BT",
        "LIVE",
        "INT",
        "FT",
        "AET",
        "PEN"
    )
}

fun String.shouldNotPollFixture(): Boolean {
    return this in listOf("TBD", "NS", "FT", "AET", "PEN", "PST", "CANC", "ABD", "AWD", "WO")
}

fun String.shouldShowLineupTab(lineups: List<FixtureDetail.Response.Lineup?>?): Boolean {
    return when (this) {
        "NS", "1H", "HT", "2H", "ET", "FT", "AET", "PEN", "LIVE" -> !lineups.isNullOrEmpty()
        else -> false
    }
}

@SuppressLint("HardwareIds")
fun getAndroidId(context: Context): String? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    } else {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }
}

fun String?.stringToLongSafely(): Long {
    return try {
        this?.toLong() ?: 0L
    } catch (e: NumberFormatException) {
        0L
    }
}

fun String?.extractLastName(): String {
    val nameParts = this?.trim()?.split("\\s+".toRegex())
    return if (nameParts?.isNotEmpty() == true) nameParts.last() else ""
}


fun String.stringToIntArraySafe(): IntArray {
    return split(",").mapNotNull { it.toIntOrNull() }.toIntArray()
}


fun Throwable.recordException() {
    FirebaseCrashlytics.getInstance().recordException(this)
}
