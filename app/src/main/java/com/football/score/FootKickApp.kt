package com.football.score

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import android.content.pm.ApplicationInfo
import android.os.StrictMode
import android.os.StrictMode.ThreadPolicy.Builder
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.WorkManager
import com.football.common.LocaleHelper
import javax.inject.Inject

@HiltAndroidApp
class FootKickApp : Application(), Configuration.Provider{

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var workManager: WorkManager
    override fun onCreate() {
        super.onCreate()
        setStrictModePolicy()
    }

    override fun getWorkManagerConfiguration() = Configuration.Builder()
        .setMinimumLoggingLevel(Log.DEBUG) // For debugging
        .setWorkerFactory(workerFactory)
        .build()

    private fun isDebuggable(): Boolean {
        return 0 != applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE
    }
    private fun setStrictModePolicy() {
       /* if (isDebuggable()) {
            StrictMode.setThreadPolicy(
                Builder().detectAll().penaltyLog().penaltyDeath().build(),
            )
        }*/
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(base, myLang))
    }

    companion object {
        var myLang = "pt-rBR"
    }
}