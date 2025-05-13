package com.football.score.app.appStartup

import android.content.Context
import androidx.startup.Initializer
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkManagerInitializer
import com.football.data.worker.FirebaseMessagingWorker
import timber.log.Timber
import java.util.concurrent.TimeUnit

class FirebaseMessagingInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        Timber.d("AppStartup: FirebaseMessagingInitializer Initialized")
        val workRequest = PeriodicWorkRequestBuilder<FirebaseMessagingWorker>(
            repeatInterval = 24,
            TimeUnit.HOURS
        ).addTag("FirebaseMessagingWorker").build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "FirebaseMessagingWorker",
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return listOf(WorkManagerInitializer::class.java, FirebaseInitializer::class.java)
    }
}