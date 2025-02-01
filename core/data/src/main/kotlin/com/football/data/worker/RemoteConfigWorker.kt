package com.football.data.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.football.common.extensions.toStringOrEmpty
import com.football.common.remoteconfig.RemoteConfigKeys.AD_UNITS
import com.football.common.remoteconfig.RemoteConfigKeys.FOLLOWING_ONBOARDING
import com.football.data.di.MyEntryPoint
import com.football.datastore.keys.PreferencesKeys.API_FOOTBALL_API_KEY
import com.football.datastore.keys.PreferencesKeys.BASE_URL
import com.football.datastore.keys.PreferencesKeys.MINIMUM_LEAGUE_SELECTION
import com.football.datastore.keys.PreferencesKeys.MINIMUM_PLAYER_SELECTION
import com.football.datastore.keys.PreferencesKeys.MINIMUM_TEAM_SELECTION
import com.football.datastore.keys.PreferencesKeys.PRIVACY_POLICY_URL
import com.football.datastore.keys.PreferencesKeys.SUGGESTED_COUNTRY
import com.football.datastore.keys.PreferencesKeys.TERMS_USE_URL
import com.football.model.remoteConfig.AdUnits
import com.football.model.remoteConfig.Onboarding
import com.football.score.database.model.AdUnit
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
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@HiltWorker
class RemoteConfigWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted private val workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    private val TAG : String= RemoteConfigWorker::class.java.simpleName
    private val myEntryPoint by lazy {
        EntryPointAccessors.fromApplication(
            appContext,
            MyEntryPoint::class.java
        )
    }
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            fetchAndActivateRemoteConfig()

            val onboarding= Firebase.remoteConfig.getString(FOLLOWING_ONBOARDING)
            val onboardingObj= Gson().fromJson(onboarding,Onboarding::class.java)

            val adUnits = Firebase.remoteConfig.getString(AD_UNITS)
            val adUnitsObj= Gson().fromJson(adUnits, AdUnits::class.java)

            adUnitsObj.forEach {
                Log.e(TAG, "AdUnits-> ${it.key.toStringOrEmpty()} ", )
                myEntryPoint.provideDataBase().adUnitDao().insertAdUnit(AdUnit(adUnit = it.adUnit.toStringOrEmpty(), key = it.key.toStringOrEmpty(), secondaryValue = it.secondaryValue))
            }
            Firebase.remoteConfig.apply {
                myEntryPoint.provideDataStore().setValue(API_FOOTBALL_API_KEY, getString(API_FOOTBALL_API_KEY))
                myEntryPoint.provideDataStore().setValue(BASE_URL, getString(BASE_URL))
                myEntryPoint.provideDataStore().setValue(PRIVACY_POLICY_URL, getString(PRIVACY_POLICY_URL))
                myEntryPoint.provideDataStore().setValue(TERMS_USE_URL, getString(TERMS_USE_URL))
            }
            myEntryPoint.provideDataStore().setValue(MINIMUM_LEAGUE_SELECTION, onboardingObj.leagueMinimumSelection?.toLong()?:0L)
            myEntryPoint.provideDataStore().setValue(MINIMUM_TEAM_SELECTION, onboardingObj.teamMinimumSelection?.toLong()?:0L)
            myEntryPoint.provideDataStore().setValue(MINIMUM_PLAYER_SELECTION, onboardingObj.playerMinimumSelection?.toLong()?:0L)
            myEntryPoint.provideDataStore().setValue(SUGGESTED_COUNTRY, onboardingObj.suggestedLeagueCountries.toStringOrEmpty())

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
