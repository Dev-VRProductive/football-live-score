package com.football.score.app.appStartup

import android.content.Context
import androidx.startup.Initializer

class SyncInitializer: Initializer<Unit> {
    override fun create(context: Context) {

    }

    override fun dependencies(): List<Class<out Initializer<*>?>?> {
        return emptyList()
    }
}