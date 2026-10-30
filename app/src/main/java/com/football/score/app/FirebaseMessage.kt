package com.football.score.app

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import com.football.common.R
import com.football.common.extensions.recordException
import com.football.common.extensions.toKickoffMessage
import com.football.common.extensions.toStringOrEmpty
import com.football.score.app.notifications.NotificationChannels
import com.football.score.app.widget.WidgetRefreshScheduler
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import timber.log.Timber
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class FirebaseMessage : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        sendNotification(message)
        refreshWidgetIfLiveMatch(message)
    }

    /**
     * The backend's live-match cron already pushes one FCM message per detected event delta
     * (goal, card, etc.), with the fixture id in `groupKey` — and already does so far more
     * promptly than the widget's old 60-second poll ever could. Piggyback on it instead of
     * polling: this fires a targeted, immediate widget refresh scoped to that exact match, with
     * no extra backend work and no exact-alarm battery cost.
     */
    private fun refreshWidgetIfLiveMatch(message: RemoteMessage) {
        val matchId = message.data["groupKey"]
        if (matchId.isNullOrBlank() || matchId == "default_match_id") return
        WidgetRefreshScheduler.enqueueTargetedRefresh(applicationContext, matchId)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    private fun sendNotification(message: RemoteMessage) {
        try {
            val title = message.data["title"] ?: message.notification?.title
            val body = message.data["body"] ?: message.notification?.body
            val type = message.data["type"]
            val subscribe = message.data["subscribe"]
            val alertKind = message.data["alertKind"]
            val deeplink = message.data["deeplink"]
            val timeStamp = message.data["timestamp"]
            val subText = message.data["subText"]
            val largeImage = message.data["largeImage"]
            val groupKey = message.data["groupKey"] ?: "default_match_id"
            val data = message.data
            Timber.d("🚀 FCM Notification Received")
            Timber.d("📩 Title: $title")
            Timber.d("📝 Body: $body")
            Timber.d("📦 Data Payload: $data")
            Timber.d("🔗 Deeplink: $deeplink")
            Timber.d("🔗 Type: $type, kind: $alertKind")
            val channelId = NotificationChannels.channelFor(alertKind, subscribe, type)

            val largeIcon =
                if (largeImage.isNullOrEmpty()) {
                    getLargwIcon(alertKind, subscribe.toStringOrEmpty(), title.toStringOrEmpty().lowercase())
                } else {
                    getBitmapFromUrl(largeImage) ?: getLargwIcon(
                        alertKind,
                        subscribe.toStringOrEmpty(),
                        title.toStringOrEmpty().lowercase()
                    )

                }

            // Deduplicate notifications per match so multiple goals/cards update the existing
            // match card in-place instead of spamming 15 separate items in the user's drawer.
            val notificationId = if (!groupKey.isNullOrBlank() && groupKey != "default_match_id") {
                groupKey.hashCode()
            } else if (!type.isNullOrBlank()) {
                type.hashCode()
            } else {
                System.currentTimeMillis().toInt()
            }

            val intent = Intent(this, MainActivity::class.java).apply {
                action = Intent.ACTION_MAIN
                addCategory(Intent.CATEGORY_LAUNCHER)
                putExtra("deeplink", deeplink)
                putExtra("notification_type", type ?: subscribe ?: "general")
                putExtra("alert_kind", alertKind)
                putExtra("fixture_id", groupKey)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            // One tap target per notification: with a shared request code, tapping an older
            // match's alert opened whichever match notified last.
            val pendingIntent = PendingIntent.getActivity(
                this, notificationId, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val bodyContent = if (type?.lowercase() == "schedule") {
                timeStamp?.toLongOrNull()?.toKickoffMessage()
            } else {
                body
            }

            val notification = NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_app_header)
                .setColor(ContextCompat.getColor(this, R.color.splash_color))
                .setLargeIcon(largeIcon)
                .setContentTitle(title)
                .setContentText(bodyContent)
                .setSubText(subText)
                .setGroup(groupKey)
                .setOnlyAlertOnce(false)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()

            notificationManager.notify(notificationId, notification)
        } catch (e: Exception) {
            e.recordException()
        }
    }

    private fun getLargwIcon(alertKind: String?, type: String, title: String): Bitmap {
        val drawableId = when (alertKind?.lowercase()) {
            "goal", "goal_disallowed", "var", "penmiss", "p_goal", "p_assist" -> R.drawable.ic_notification_goal
            "red_card", "red", "p_red" -> R.drawable.baseline_red_card
            "yellow" -> R.drawable.baseline_yellow_card
            "sub", "p_sub" -> R.drawable.ic_notification_transfer
            "reminder", "postponed" -> R.drawable.baseline_calendar_month_24
            null -> legacyIconFor(type, title)
            else -> R.drawable.ic_app_header
        }

        return getBitmapFromVectorDrawable(this, drawableId)
    }

    // Pushes from servers before alertKind existed only carry the API event type
    private fun legacyIconFor(type: String, title: String): Int {
        return when (type.lowercase()) { // Normalize to lowercase
            "substitution", "subst" -> R.drawable.ic_notification_transfer
            "red_card" -> R.drawable.baseline_red_card
            "yellow_card" -> R.drawable.baseline_yellow_card
            "var", "own_goal", "penalty", "goal", "normal_goal" -> R.drawable.ic_notification_goal
            "schedule" -> R.drawable.baseline_calendar_month_24
            "card" -> {
                if (title.contains("yellow")) {
                    R.drawable.baseline_yellow_card
                } else if (title.contains("red")) {
                    R.drawable.baseline_red_card
                } else {
                    R.drawable.ic_app_header
                }
            }

            else -> R.drawable.ic_app_header // Default icon
        }
    }

    fun getBitmapFromUrl(imageUrl: String): Bitmap? {
        return try {
            val url = URL(imageUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.doInput = true
            connection.connect()
            val input = connection.inputStream
            BitmapFactory.decodeStream(input)
        } catch (e: IOException) {
            e.recordException()
            null
        }
    }

    // Convert VectorDrawable to Bitmap
    private fun getBitmapFromVectorDrawable(context: Context, drawableId: Int): Bitmap {
        val drawable =
            ResourcesCompat.getDrawable(context.resources, drawableId, null) ?: return createBitmap(
                1,
                1
            )

        val bitmap = createBitmap(drawable.intrinsicWidth, drawable.intrinsicHeight)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)

        return bitmap
    }
}
