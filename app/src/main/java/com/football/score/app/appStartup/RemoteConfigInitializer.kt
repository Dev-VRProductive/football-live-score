package com.football.score.app.appStartup

import android.content.Context
import android.util.Log
import androidx.startup.Initializer
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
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

    fun cancelPeriodicWorkerIfScheduled(context: Context) {
        val workManager = WorkManager.getInstance(context)
        val workerTag = "RemoteConfigWorker"

        // Fetch all workers with the given tag
        workManager.getWorkInfosByTagLiveData(workerTag).observeForever { workInfos ->
            val isWorkerScheduled =
                workInfos.any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING }

            if (isWorkerScheduled) {
                workManager.cancelAllWorkByTag(workerTag)
                Log.d("WorkManager", "Periodic worker canceled.")
            } else {
                Log.d("WorkManager", "No periodic worker found.")
            }
        }
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return listOf(WorkManagerInitializer::class.java, FirebaseInitializer::class.java)
    }
}