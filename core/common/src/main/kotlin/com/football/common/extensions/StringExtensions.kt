package com.football.common.extensions

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import com.football.common.R
import com.football.model.FixtureDetail
import com.google.gson.Gson

import com.google.firebase.crashlytics.FirebaseCrashlytics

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
    try {
        val  browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(browserIntent)
    } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
    }
}
fun Context.shareApp() {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, getString(R.string.share_message)) // Share the app link
            //setPackage("com.whatsapp") // Example: Share to WhatsApp. Remove or comment out to show all sharing options

        }

        startActivity(Intent.createChooser(intent, "Share app")) // Show the share dialog
    } catch (e: Exception) {
        // Handle exceptions (e.g., if no sharing apps are installed)
        Toast.makeText(this, "Error sharing app", Toast.LENGTH_SHORT).show()
        e.printStackTrace()
    }
}

fun Context.openGmailWithEmail() {
    try {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:") // Use mailto: for sending emails
            putExtra(Intent.EXTRA_EMAIL, arrayOf(getString(R.string.contact_email))) // Recipient email address
            putExtra(Intent.EXTRA_SUBJECT, "Format11 App Feedback") // Email subject
            // If you want to specify ONLY Gmail, use this (but it's less user-friendly):
            // setPackage("com.google.android.gm")  // Target Gmail app specifically (optional)
        }

        startActivity(Intent.createChooser(intent, "Send email")) // Show chooser (recommended)

    } catch (e: Exception) {
        // Handle exceptions (e.g., if no email app is installed)
        Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
        e.printStackTrace()
    }
}

fun String.stringToIntArraySafe(): IntArray {
    return split(",").mapNotNull { it.toIntOrNull() }.toIntArray()
}



fun Throwable.recordException() {
    FirebaseCrashlytics.getInstance().recordException(this)
}
