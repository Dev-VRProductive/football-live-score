package com.football.common.extensions

import android.content.Context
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
