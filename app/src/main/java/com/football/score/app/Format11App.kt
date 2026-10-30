package com.football.score.app

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager
import com.football.common.LocaleHelper
import com.football.common.network.di.ApplicationScope
import com.football.data.worker.BootstrapFavoritesWorker
import com.football.datastore.keys.PreferencesKeys
import com.football.domain.repository.DataStoreRepository
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class Format11App : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory


    @Inject
    lateinit var dataStoreRepository: DataStoreRepository

    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        setStrictModePolicy()

        applicationScope.launch {
            dataStoreRepository.getAppLanguage().collectLatest {
                myLang = it
            }
        }

        // Once per install: users who never got the bootstrap API's default teams and leagues
        // (installed before onboarding offered them) get them in the background
        applicationScope.launch {
            if (dataStoreRepository.getString(PreferencesKeys.FAVORITES_BOOTSTRAP_APPLIED).first() != true.toString()) {
                WorkManager.getInstance(this@Format11App).enqueueUniqueWork(
                    BootstrapFavoritesWorker.UNIQUE_NAME,
                    ExistingWorkPolicy.KEEP,
                    BootstrapFavoritesWorker.request(),
                )
            }
        }

        // Idempotent (KEEP policy) — ensures the widget safety-net sweep survives a process
        // restart even if the user pinned widgets in a previous session.
        com.football.score.app.widget.WidgetRefreshScheduler.ensurePeriodicSafetyNetScheduled(this)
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