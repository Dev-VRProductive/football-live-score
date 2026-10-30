package com.football.score.app.appStartup

import android.content.Context
import androidx.startup.Initializer
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkManagerInitializer
import com.football.data.messaging.FootballTopic
import com.football.data.worker.SyncDataWorker
import com.football.data.worker.TopicSyncWorker
import timber.log.Timber

class SyncInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        Timber.d("AppStartup: SyncInitializer Initialized")
        val workRequest =
            OneTimeWorkRequestBuilder<SyncDataWorker>().addTag("SyncDataWorker").build()
        // Topics are synced after the restore, so a reinstall gets its alert choices back first
        WorkManager.getInstance(context)
            .beginUniqueWork("SyncDataWorker", ExistingWorkPolicy.REPLACE, workRequest)
            .then(TopicSyncWorker.request())
            .enqueue()
        // Debug builds get every match alert, for testing notifications for real

        FootballTopic.setTestingTopic(enabled = com.football.network.BuildConfig.DEBUG)
    }


    override fun dependencies(): List<Class<out Initializer<*>?>?> {
        return listOf(WorkManagerInitializer::class.java, FirebaseInitializer::class.java)
    }
}