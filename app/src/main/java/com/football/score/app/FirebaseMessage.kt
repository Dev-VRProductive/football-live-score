package com.football.score.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.football.common.extensions.recordException
import com.football.common.extensions.toStringOrEmpty
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FirebaseMessage : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        sendNotification(message)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    private fun sendNotification(message: RemoteMessage) {
        try {
            val title = message.notification?.title ?: "Football Update"
            val body = message.notification?.body ?: "New event occurred!"
            val teamId = message.data["teamId"] // Example: Passing teamId
            val type = message.data["type"]
            val subscribe = message.data["subscribe"]
            val notificationChannel = getNotificationType(subscribe.toStringOrEmpty())
            val intent = Intent(this, MainActivity::class.java).apply {
                action = Intent.ACTION_MAIN
                addCategory(Intent.CATEGORY_LAUNCHER)
                putExtra("teamId", teamId) // Pass data to MainActivity
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            val pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )

            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    type,
                    notificationChannel,
                    NotificationManager.IMPORTANCE_HIGH
                )
                notificationManager.createNotificationChannel(channel)
            }
            val largeIcon = getLargeIcon(type.toStringOrEmpty())

            val notification = NotificationCompat.Builder(this, type.toStringOrEmpty())
                .setSmallIcon(com.football.common.R.drawable.ic_app_header)
                .setColor(ContextCompat.getColor(this, R.color.splash_color))
                // Use a small icon for status bar
                .setLargeIcon(largeIcon) // Set the large icon
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH) // Large icon in expanded view
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()


            notificationManager.notify(0, notification)
        } catch (e: Exception) {
            e.recordException()
        }
    }

    private fun getLargeIcon(type: String): Bitmap {
        val drawableId = when (type.lowercase()) { // Normalize to lowercase
            "goal" -> com.football.common.R.drawable.goal
            "substitution" -> com.football.common.R.drawable.ic_transfer
            "red_card" -> com.football.common.R.drawable.baseline_red_card
            "yellow_card" -> com.football.common.R.drawable.baseline_yellow_card
            "penalty" -> com.football.common.R.drawable.goal
            "own_goal" -> com.football.common.R.drawable.goal
            "var" -> com.football.common.R.drawable.goal
            "schedule" -> com.football.common.R.drawable.baseline_calendar_month_24
            else -> com.football.common.R.drawable.ic_app_header_primary // Default icon
        }

        return getBitmapFromVectorDrawable(this, drawableId)
    }


    private fun getNotificationType(type: String): String {
        return when (type) {
            "league" -> "League Updates"
            "team" -> "Team Alerts"
            "fixture" -> "Match Alerts"
            "player" -> "Player Highlights"
            "match" -> "Live Match Notifications"
            "goal" -> "Goal Alerts"
            "substitution" -> "Substitution Updates"
            "red_card" -> "Red Card Alerts"
            "yellow_card" -> "Yellow Card Alerts"
            else -> "Football Live Updates" // Default channel
        }
    }

    // Convert VectorDrawable to Bitmap
    private fun getBitmapFromVectorDrawable(context: Context, drawableId: Int): Bitmap {
        val drawable = ResourcesCompat.getDrawable(context.resources, drawableId, null)
            ?: return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)

        val bitmap = Bitmap.createBitmap(
            drawable.intrinsicWidth,
            drawable.intrinsicHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)

        return bitmap
    }
}
