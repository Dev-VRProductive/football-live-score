package com.football.data.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.football.data.di.MyEntryPoint
import com.google.firebase.messaging.FirebaseMessaging
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import timber.log.Timber

@HiltWorker
class FirebaseMessagingWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted private val workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    private val myEntryPoint by lazy {
        EntryPointAccessors.fromApplication(
            appContext,
            MyEntryPoint::class.java
        )
    }
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val result=  FirebaseMessaging.getInstance().token.await()
            Timber.d("FCMTOKEN: $result")
            myEntryPoint.provideFireStore().addFCMToken( fcmToken = result)
            Result.success()
        } catch (e: Exception) {
            Timber.d("RemoteConfigWorker Unexpected error: ${e.message}")
            Result.failure()
        }
    }

}
