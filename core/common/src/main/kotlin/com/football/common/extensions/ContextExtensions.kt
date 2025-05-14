package com.football.common.extensions

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.football.common.R
import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream

fun Context.opeWebPage(url: String) {
    try {
        val browserIntent = Intent(Intent.ACTION_VIEW, url.toUri())
        startActivity(browserIntent)
    } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
    }
}

fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

fun Context.shareApp() {
    try {
        // Get the promotional image from drawable and save it in cache
        val imageUri =
            getImageUriFromDrawable(this, R.drawable.promo_image) // Replace with your image name

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri) // Attach image
            putExtra(Intent.EXTRA_TEXT, getString(R.string.share_message))
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_app_subject))
            // Attach share message
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) // Ensure the receiving app can access the image
        }

        startActivity(Intent.createChooser(shareIntent, "Share app")) // Show the share dialog
    } catch (e: Exception) {
        Timber.d("shareApp: ${e.localizedMessage}")
        Toast.makeText(this, "Error sharing app", Toast.LENGTH_SHORT).show()
        e.printStackTrace()
    }
}

fun getImageUriFromDrawable(context: Context, drawableId: Int): Uri? {
    val bitmap =
        BitmapFactory.decodeResource(context.resources, drawableId) // Load image from drawable
    val cachePath = File(context.cacheDir, "images").apply { mkdirs() } // Create cache directory
    val file = File(cachePath, "promo_image.png") // Create image file

    try {
        FileOutputStream(file).use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream) // Save bitmap as PNG
        }
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }

    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider", // Ensure this matches your `AndroidManifest.xml` provider
        file
    )
}

fun Context.openGmailForFeedback() {
    try {
        val appVersion = packageManager.getPackageInfo(packageName, 0).versionName
        val deviceModel = Build.MODEL
        val androidVersion = Build.VERSION.RELEASE
        val packageName = packageName
        val emailSubject = "User Feedback for Format11 App"
        val emailBody = getString(
            R.string.feedback_email_body,
            appVersion,
            deviceModel,
            androidVersion,
            packageName
        )
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = "mailto:".toUri() // Use mailto: for sending emails
            putExtra(
                Intent.EXTRA_EMAIL,
                arrayOf(getString(R.string.contact_email))
            ) // Recipient email address
            putExtra(Intent.EXTRA_SUBJECT, emailSubject)
            putExtra(Intent.EXTRA_TEXT, emailBody)
            // Email subject
            // If you want to specify ONLY Gmail, use this (but it's less user-friendly):
            // setPackage("com.google.android.gm")  // Target Gmail app specifically (optional)
        }

        startActivity(Intent.createChooser(intent, "Send Feedback")) // Show chooser (recommended)

    } catch (e: Exception) {
        // Handle exceptions (e.g., if no email app is installed)
        Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
        e.printStackTrace()
    }
}
fun Context.openPlayStoreRating() {
    val packageName = this.packageName
    try {
        val intent = Intent(
            Intent.ACTION_VIEW,
            "market://details?id=$packageName".toUri()
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
            addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        }
        this.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        val intent = Intent(
            Intent.ACTION_VIEW,
            "https://play.google.com/store/apps/details?id=$packageName".toUri()
        )
        this.startActivity(intent)
    }
}

fun Context.getLocalizedFixtureStatus( shortStatus: String): String {
    return when (shortStatus.lowercase()) {
        "tbd" -> getString(R.string.status_tbd)
        "ns" -> getString(R.string.status_ns)
        "1h" -> getString(R.string.status_1h)
        "ht" -> getString(R.string.status_ht)
        "2h" -> getString(R.string.status_2h)
        "et" -> getString(R.string.status_et)
        "bt" -> getString(R.string.status_bt)
        "p" -> getString(R.string.status_p)
        "susp" -> getString(R.string.status_susp)
        "int" -> getString(R.string.status_int)
        "ft" -> getString(R.string.status_ft)
        "aet" -> getString(R.string.status_aet)
        "pen" -> getString(R.string.status_pen)
        "pst" -> getString(R.string.status_pst)
        "canc" -> getString(R.string.status_canc)
        "abd" -> getString(R.string.status_abd)
        "awd" -> getString(R.string.status_awd)
        "wo" -> getString(R.string.status_wo)
        "live" -> getString(R.string.status_live)
        else -> shortStatus // fallback to raw if no match
    }
}