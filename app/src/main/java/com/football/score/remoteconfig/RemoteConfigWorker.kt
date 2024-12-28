package com.football.score.remoteconfig

import kotlinx.coroutines.tasks.await
import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.football.common.network.Dispatcher
import com.football.common.network.NiaDispatchers
import com.football.common.remoteconfig.RemoteConfigKeys.LEAGUES_LISTING_INTERVAL
import com.football.common.remoteconfig.RemoteConfigKeys.TEAM_INFO_LISTING_INTERVAL
import com.football.data.repository.datastore.DataStoreRepository
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.ktx.remoteConfig
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltWorker
class RemoteConfigWorker @AssistedInject constructor(
    private val dataStoreRepository: DataStoreRepository,
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            fetchAndActivateRemoteConfig()

            val leaguesListingInterval = Firebase.remoteConfig.getLong(LEAGUES_LISTING_INTERVAL)
            val teamInfoListingInterval = Firebase.remoteConfig.getLong(TEAM_INFO_LISTING_INTERVAL)

            // Data validation
            if (leaguesListingInterval <= 0 || teamInfoListingInterval <= 0) {
                Log.e("RemoteConfigWorker", "Invalid intervals in Remote Config.")
                return@withContext Result.failure()
            }

            dataStoreRepository.setApiCallInterval(LEAGUES_LISTING_INTERVAL, leaguesListingInterval)
            dataStoreRepository.setApiCallInterval(
                TEAM_INFO_LISTING_INTERVAL,
                teamInfoListingInterval
            )

            Result.success()
        } catch (e: FirebaseRemoteConfigException) {
            Log.e("RemoteConfigWorker", "Failed to fetch Remote Config: ${e.message}")
            Result.retry() // Retry the work request
        } catch (e: Exception) {
            Log.e("RemoteConfigWorker", "Unexpected error: ${e.message}")
            Result.failure()
        }
    }

    private suspend fun fetchAndActivateRemoteConfig() {
        Firebase.remoteConfig.fetchAndActivate().await()
    }
}
