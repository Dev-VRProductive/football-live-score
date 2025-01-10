package com.football.data.worker

import kotlinx.coroutines.tasks.await
import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.football.common.extensions.toStringOrEmpty
import com.football.common.remoteconfig.RemoteConfigKeys.FOLLOWING_ONBOARDING
import com.football.common.remoteconfig.RemoteConfigKeys.LEAGUES_LISTING_INTERVAL
import com.football.common.remoteconfig.RemoteConfigKeys.TEAM_INFO_LISTING_INTERVAL
import com.football.common.remoteconfig.RemoteConfigKeys.TEAM_SQUAD_INTERVAL
import com.football.data.di.MyEntryPoint
import com.football.datastore.keys.PreferencesKeys.MINIMUM_LEAGUE_SELECTION
import com.football.datastore.keys.PreferencesKeys.MINIMUM_PLAYER_SELECTION
import com.football.datastore.keys.PreferencesKeys.MINIMUM_TEAM_SELECTION
import com.football.datastore.keys.PreferencesKeys.SUGGESTED_COUNTRY
import com.football.model.remoteConfig.Onboarding
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import com.google.gson.Gson
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class RemoteConfigWorker @AssistedInject constructor(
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
            fetchAndActivateRemoteConfig()

            val leaguesListingInterval = Firebase.remoteConfig.getLong(LEAGUES_LISTING_INTERVAL)
            val teamInfoListingInterval = Firebase.remoteConfig.getLong(TEAM_INFO_LISTING_INTERVAL)
            val teamSquadInterval = Firebase.remoteConfig.getLong(TEAM_SQUAD_INTERVAL)
            val onboarding= Firebase.remoteConfig.getString(FOLLOWING_ONBOARDING)
            val gson=Gson()
            val onboardingObj= Gson().fromJson(onboarding,Onboarding::class.java)

            // Data validation
            if (leaguesListingInterval <= 0 || teamInfoListingInterval <= 0) {
                Log.e("RemoteConfigWorker", "Invalid intervals in Remote Config.")
                return@withContext Result.failure()
            }
            Log.e( "RemoteConfigWorker: ",leaguesListingInterval.toStringOrEmpty() )

            myEntryPoint.provideDataStore().setValue(LEAGUES_LISTING_INTERVAL, leaguesListingInterval)
            myEntryPoint.provideDataStore().setValue(MINIMUM_LEAGUE_SELECTION, onboardingObj.leagueMinimumSelection?.toLong()?:0L)
            myEntryPoint.provideDataStore().setValue(MINIMUM_TEAM_SELECTION, onboardingObj.teamMinimumSelection?.toLong()?:0L)
            myEntryPoint.provideDataStore().setValue(MINIMUM_PLAYER_SELECTION, onboardingObj.playerMinimumSelection?.toLong()?:0L)
            myEntryPoint.provideDataStore().setValue(SUGGESTED_COUNTRY, onboardingObj.suggestedLeagueCountries.toStringOrEmpty())
            myEntryPoint.provideDataStore().setValue(
                TEAM_INFO_LISTING_INTERVAL,
                teamInfoListingInterval
            )
            myEntryPoint.provideDataStore().setValue(
                TEAM_SQUAD_INTERVAL,
                teamSquadInterval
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
        val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 3600
        }
        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.fetchAndActivate().await()
    }
}
