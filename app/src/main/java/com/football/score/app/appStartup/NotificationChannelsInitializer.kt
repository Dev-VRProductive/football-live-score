package com.football.score.app.appStartup

import android.content.Context
import androidx.startup.Initializer
import com.football.score.app.notifications.NotificationChannels

/** Creates the alert categories before any push can arrive, so even the first one is filed correctly. */
class NotificationChannelsInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        NotificationChannels.ensureCreated(context)
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
