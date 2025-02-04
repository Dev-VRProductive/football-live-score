package com.football.score.app.appStartup

import android.content.Context
import android.util.Log
import androidx.startup.Initializer
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.football.data.worker.RemoteConfigWorker
import java.util.concurrent.TimeUnit

class RemoteConfigInitializer: Initializer<Unit> {
    override fun create(context: Context) {
        Log.d("AppStartup:"," RemoteConfigInitializer Initialized")
        val workRequest = PeriodicWorkRequestBuilder<RemoteConfigWorker>(
            repeatInterval = 24,
            TimeUnit.HOURS
        ).addTag("RemoteConfigWorker").build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "RemoteConfigWorker",
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return listOf(WorkManagerInitializer::class.java)
    }
}