package com.football.data.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.football.common.extensions.getAndroidId
import com.football.common.extensions.toLeague
import com.football.data.di.MyEntryPoint
import com.football.data.firestore.FireStoreDocument.USERS
import com.football.data.firestore.FireStoreFields
import com.football.data.firestore.FireStoreParam
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@HiltWorker
class SyncDataWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted private val workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    private val TAG : String= SyncDataWorker::class.java.simpleName
    private val myEntryPoint by lazy {
        EntryPointAccessors.fromApplication(
            appContext,
            MyEntryPoint::class.java
        )
    }
    private val db = FirebaseFirestore.getInstance()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {


            Result.success()
        } catch (e: FirebaseRemoteConfigException) {
            Log.e("RemoteConfigWorker", "Failed to fetch Remote Config: ${e.message}")
            Result.retry() // Retry the work request
        } catch (e: Exception) {
            Log.e("RemoteConfigWorker", "Unexpected error: ${e.message}")
            Result.failure()
        }
    }
    private suspend fun addFavoriteLeagues(){
         try {
            val db = FirebaseFirestore.getInstance()
            val usersCollection = db.collection(USERS) /* Replace "users" with your collection name */

            // 1. Find the document with the matching uniqueDeviceId
            val querySnapshot: QuerySnapshot = usersCollection
                .whereEqualTo(FireStoreParam.DEVICE_ID, getAndroidId(appContext))
                .get().await()

            if (!querySnapshot.isEmpty) {
                val document = querySnapshot.documents[0] // Get the first document (should be only one)
                val favLeagues = document.get(FireStoreFields.LEAGUES) as? List<Int> // Get the fav_teams list
                val favTeams = document.get(FireStoreFields.TEAMS) as? List<Int> // Get the fav_teams list
                val favPlayers = document.get(FireStoreFields.PLAYERS) as? List<Int> // Get the fav_teams list

                val items = myEntryPoint.provideLeagueRepository().getLeagues(hashMap = hashMapOf())
               favLeagues?.map {leagueId->
                   items.response?.filter { it?.league?.id==leagueId }?.map { it->
                       it?.league?.apply {
                           myEntryPoint.favoriteRepository().addLeagueToFavorite(this.toLeague(true))
                       }
                   }
               }

                val teams = myEntryPoint.provideLeagueRepository().getLeagues(hashMap = hashMapOf())
               favLeagues?.map {leagueId->
                   items.response?.filter { it?.league?.id==leagueId }?.map { it->
                       it?.league?.apply {
                           myEntryPoint.favoriteRepository().addLeagueToFavorite(this.toLeague(true))
                       }
                   }
               }
            } else {
                Log.d("Firestore", "No user document found for this device ID.")
            }
        } catch (e: Exception) {
            Log.e("Firestore", "Error fetching user data: ${e.message}")
             // Return null if there's an error
        }
    }


    private suspend fun fetchAndActivateRemoteConfig() {
        val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 3600
        }
        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.fetchAndActivate().await()
    }
}