package com.football.score.app

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.football.common.LocaleHelper
import com.football.domain.repository.DataStoreRepository
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class Format11App : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory


    @Inject
    lateinit var dataStoreRepository: DataStoreRepository
    override fun onCreate() {
        super.onCreate()
        setStrictModePolicy()

        val scope = CoroutineScope(Dispatchers.IO)
        scope.launch {
            dataStoreRepository.getAppLanguage().collectLatest {
                myLang = it
            }
        }

        scheduleRemoteConfigWorker()
    }

    private fun scheduleRemoteConfigWorker() {
        try {
            val workRequest = androidx.work.PeriodicWorkRequestBuilder<com.football.data.worker.RemoteConfigWorker>(
                24, java.util.concurrent.TimeUnit.HOURS
            ).addTag("PeriodRemoteConfigWorker").build()

            androidx.work.WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "PeriodRemoteConfigWorker",
                androidx.work.ExistingPeriodicWorkPolicy.REPLACE,
                workRequest
            )
        } catch (e: Exception) {
            Timber.e(e)
        }
    }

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

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG) // For debugging
            .setWorkerFactory(workerFactory)
            .build()


    companion object {
        var myLang = LocaleHelper.getSupportedLanguage()
    }

    class ReleaseTree : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            if (priority == Log.ERROR || priority == Log.WARN) {
                val prefix = tag?.let { "[$it] " } ?: ""
                FirebaseCrashlytics.getInstance().log("$prefix$message")
                if (t != null) {
                    FirebaseCrashlytics.getInstance().recordException(t)
                }
            }
        }
    }
}