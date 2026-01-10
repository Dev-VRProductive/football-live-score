package com.football.score.app.appStartup

import android.content.Context

import androidx.startup.Initializer
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkManagerInitializer
import com.football.common.extensions.recordException
import com.football.data.worker.RemoteConfigWorker
import timber.log.Timber
import java.util.concurrent.TimeUnit

class RemoteConfigInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        try {
            Timber.d("AppStartup:  RemoteConfigInitializer Initialized")
            val workRequest = PeriodicWorkRequestBuilder<RemoteConfigWorker>(
                repeatInterval = 24,
                TimeUnit.HOURS
            ).addTag("PeriodRemoteConfigWorker").build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "PeriodRemoteConfigWorker",
                ExistingPeriodicWorkPolicy.REPLACE,
                workRequest
            )

            cancelPeriodicWorkerIfScheduled(context)
        } catch (e: Exception) {
            e.recordException()
        }
    }

    private fun cancelPeriodicWorkerIfScheduled(context: Context) {
        val workManager = WorkManager.getInstance(context)
        val workerTag = "RemoteConfigWorker"

        // Simply cancel any work with the old tag. Passively harmless if none exists.
        workManager.cancelAllWorkByTag(workerTag)
        Timber.tag("WorkManager").d("Scheduled cancellation of old worker: $workerTag")
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return listOf(WorkManagerInitializer::class.java, FirebaseInitializer::class.java)
    }
}