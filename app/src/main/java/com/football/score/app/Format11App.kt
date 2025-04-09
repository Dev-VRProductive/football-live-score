package com.football.score.app

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import com.football.common.LocaleHelper
import com.football.common.Utils.logNonFatalException
import com.football.data.repository.datastore.DataStoreRepository
import com.google.firebase.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.ktx.appCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.ktx.Firebase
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
    lateinit var workManager: WorkManager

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
        FirebaseApp.initializeApp(this)
        if (com.football.network.BuildConfig.DEBUG) {
            Log.e("onCreate: ", "Debug")
            Timber.plant(Timber.DebugTree()) // Logs in debug mode
        } else {
            Log.e("onCreate: ", "ReleaseTree")
            Timber.plant(ReleaseTree()) // No logs in production
        }
        Firebase.crashlytics.isCrashlyticsCollectionEnabled = !BuildConfig.DEBUG

        try {
            val appCheck = FirebaseAppCheck.getInstance()
            if (BuildConfig.DEBUG) {
                Firebase.appCheck.installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance(),
                )
            } else {
                appCheck.installAppCheckProviderFactory(
                    PlayIntegrityAppCheckProviderFactory.getInstance()
                )
            }
        } catch (e: Exception) {
            logNonFatalException(e)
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
            // Don't log anything in release mode
        }
    }
}