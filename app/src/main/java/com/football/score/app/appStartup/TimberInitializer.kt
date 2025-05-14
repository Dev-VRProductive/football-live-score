package com.football.score.app.appStartup

import android.content.Context
import android.util.Log
import androidx.startup.Initializer
import com.football.score.app.Format11App.ReleaseTree
import timber.log.Timber

class TimberInitializer : Initializer<Unit> {
    override fun create(context: Context) {

        if (com.football.network.BuildConfig.DEBUG) {
            Log.e("onCreate: ", "Debug")
            Timber.plant(Timber.DebugTree()) // Logs in debug mode
        } else {
            Log.e("onCreate: ", "ReleaseTree")
            Timber.plant(ReleaseTree()) // No logs in production
        }
    }

    override fun dependencies(): List<Class<out Initializer<*>?>?> {
        return listOf()
    }
}