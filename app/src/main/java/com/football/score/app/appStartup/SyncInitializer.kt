package com.football.score.app.appStartup

import android.content.Context
import androidx.startup.Initializer
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkManagerInitializer
import com.football.data.worker.SyncDataWorker
import timber.log.Timber

class SyncInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        Timber.d("AppStartup: SyncInitializer Initialized")
        val workRequest =
            OneTimeWorkRequestBuilder<SyncDataWorker>().addTag("SyncDataWorker").build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "SyncDataWorker", ExistingWorkPolicy.REPLACE, workRequest
        )
    }


    override fun dependencies(): List<Class<out Initializer<*>?>?> {
        return listOf(WorkManagerInitializer::class.java, FirebaseInitializer::class.java)
    }
}