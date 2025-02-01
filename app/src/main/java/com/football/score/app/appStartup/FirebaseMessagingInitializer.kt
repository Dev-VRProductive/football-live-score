package com.football.score.app.appStartup

import android.content.Context
import android.util.Log
import androidx.startup.Initializer
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.football.data.worker.FirebaseMessagingWorker
import com.football.data.worker.RemoteConfigWorker
import java.util.concurrent.TimeUnit

class FirebaseMessagingInitializer: Initializer<Unit> {
    override fun create(context: Context) {
        Log.d("AppStartup:"," FirebaseMessagingInitializer Initialized")
        val workRequest = PeriodicWorkRequestBuilder<FirebaseMessagingWorker>(
            repeatInterval = 24,
            TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "FirebaseMessagingWorker",
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return listOf(WorkManagerInitializer::class.java)
    }
}