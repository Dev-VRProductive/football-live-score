package com.football.score.app.appStartup

import android.content.Context
import androidx.startup.Initializer
import com.football.score.app.Format11App.ReleaseTree
import timber.log.Timber

class TimberInitializer : Initializer<Unit> {
    override fun create(context: Context) {

        if (com.football.network.BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree()) // Logs in debug mode
            Timber.tag("onCreate: ").e("Debug")
        } else {
            Timber.plant(ReleaseTree()) // No logs in production
            Timber.tag("onCreate: ").e("ReleaseTree")
        }
    }

    override fun dependencies(): List<Class<out Initializer<*>?>?> {
        return listOf()
    }
}