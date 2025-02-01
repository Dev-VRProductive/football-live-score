package com.football.common.extensions

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.Color
import com.football.model.FixtureDetail
import com.google.gson.Gson


fun Any?.toStringOrEmpty() = this?.toString() ?: ""
fun Any?.toStringOrHypen() = this?.toString() ?: " - "


fun String.isNumericRegex() :Boolean {
    val regex = "-?\\d+(\\.\\d+)?".toRegex()
    return matches(regex)
}
fun Char.standingFormColor(): Color {
    return when(this){
        'W'-> GreenColor
        'L'-> RedColor
        else-> DrawColor
    }
}
fun <A> String.fromJson(type: Class<A>): A {
    return Gson().fromJson(this, type)
}

fun <A> A.toJson(): String? {
    return Gson().toJson(this)
}

fun String?.defaultPersonColor()= this?:"ffffff"

fun String.shouldShowEventsTab(): Boolean {
    return this in listOf(
        "1H", "HT", "2H", "ET", "P", "BT","LIVE", // Live statuses
        "FT", "AET", "PEN"               // Completed statuses
    )
}
fun liveMatches():String{
    return "1H-HT-2H-ET-P-BT-SUSP-INT-LIVE"
}

fun String.shouldShowPredictionsTab(): Boolean {
    return this == "NS" || this in listOf("1H", "HT", "2H", "ET", "P")
}

fun String.shouldNotPollFixture():Boolean{
    return this in listOf("TBD","NS","FT","AET","PEN","PST","CANC","ABD","AWD","WO")
}

fun String.shouldShowLineupTab( lineups: List<FixtureDetail.Response.Lineup?>?): Boolean {
    return when (this) {
        "NS", "1H", "HT", "2H", "ET", "FT", "AET", "PEN","LIVE" -> !lineups.isNullOrEmpty()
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
        this?.toLong()?:0L
    } catch (e: NumberFormatException) {
        0L
    }
}
fun String?.extractLastName(): String {
    val nameParts = this?.trim()?.split("\\s+".toRegex())
    return if (nameParts?.isNotEmpty() == true) nameParts.last() else ""
}

fun Context.opeWebPage(url: String){
    val  browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    startActivity(browserIntent)
}

fun String.stringToIntArraySafe(): IntArray {
    return split(",").mapNotNull { it.toIntOrNull() }.toIntArray()
}