package com.football.data.repository.alerts

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager
import com.football.data.worker.TopicSyncWorker
import com.football.domain.repository.TopicSync
import javax.inject.Inject

class TopicSyncImp @Inject constructor(private val context: Context) : TopicSync {
    override fun requestSync() {
        // REPLACE plus a short delay: flipping several switches in a row ends in one run
        WorkManager.getInstance(context).enqueueUniqueWork(
            TopicSyncWorker.UNIQUE_NAME,
            ExistingWorkPolicy.REPLACE,
            TopicSyncWorker.request(initialDelaySeconds = 2),
        )
    }
}
