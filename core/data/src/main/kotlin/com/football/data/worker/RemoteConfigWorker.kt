package com.football.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.football.common.extensions.toStringOrEmpty
import com.football.common.remoteconfig.RemoteConfigKeys.AD_UNITS
import com.football.common.remoteconfig.RemoteConfigKeys.FOLLOWING_ONBOARDING
import com.football.common.remoteconfig.RemoteConfigKeys.IN_APP_UPDATE_SETUP
import com.football.common.remoteconfig.RemoteConfigKeys.SECONDARY_APP_URLS
import com.football.data.di.MyEntryPoint
import com.football.datastore.keys.PreferencesKeys.API_FOOTBALL_API_KEY
import com.football.datastore.keys.PreferencesKeys.BASE_URL
import com.football.datastore.keys.PreferencesKeys.ENABLE_IN_APP_UPDATE
import com.football.datastore.keys.PreferencesKeys.FLEXIBLE_APP_VERSION_CODE
import com.football.datastore.keys.PreferencesKeys.FORCE_APP_VERSION_CODE
import com.football.datastore.keys.PreferencesKeys.IN_APP_UPDATE_TYPE
import com.football.datastore.keys.PreferencesKeys.MINIMUM_LEAGUE_SELECTION
import com.football.datastore.keys.PreferencesKeys.MINIMUM_PLAYER_SELECTION
import com.football.datastore.keys.PreferencesKeys.MINIMUM_TEAM_SELECTION
import com.football.datastore.keys.PreferencesKeys.SUGGESTED_COUNTRY
import com.football.datastore.keys.PreferencesKeys.SYNC_WITH_FIRESTORE
import com.football.model.remoteConfig.AdUnitsItem
import com.football.model.remoteConfig.InAppUpdate
import com.football.model.remoteConfig.Onboarding
import com.football.model.remoteConfig.SecondaryUrl
import com.football.score.database.model.AdUnit
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import timber.log.Timber

@HiltWorker
class RemoteConfigWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted private val workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    private val TAG: String = RemoteConfigWorker::class.java.simpleName
    private val myEntryPoint by lazy {
        EntryPointAccessors.fromApplication(
            appContext, MyEntryPoint::class.java
        )
    }
    val cacheExpiration = 24 * 60 * 60L  // 24 hours in seconds

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            fetchAndActivateRemoteConfig()

            adUnitSetup()

            inAppUpdateSetup()
            secondUrlSetup()

            coreItemSetup()

            onBoardingSetup()

            Result.success()
        } catch (e: FirebaseRemoteConfigException) {
            Timber.e(e)
            Result.retry() // Retry the work request
        } catch (e: Exception) {
            Timber.e(e)

            Result.failure()
        }
    }

    private suspend fun onBoardingSetup() {
        val onboarding = Firebase.remoteConfig.getString(FOLLOWING_ONBOARDING)
        val onboardingObj = myEntryPoint.provideJson().decodeFromString<Onboarding>(onboarding)
        if (onboardingObj.leagueMinimumSelection != null) {
            myEntryPoint.provideDataStore().setValue(
                MINIMUM_LEAGUE_SELECTION, onboardingObj.leagueMinimumSelection?.toLong() ?: 0L
            )
        }
        if (onboardingObj.teamMinimumSelection != null) {
            myEntryPoint.provideDataStore().setValue(
                MINIMUM_TEAM_SELECTION, onboardingObj.teamMinimumSelection?.toLong() ?: 0L
            )

        }
        if (onboardingObj.playerMinimumSelection != null) {
            myEntryPoint.provideDataStore().setValue(
                MINIMUM_PLAYER_SELECTION, onboardingObj.playerMinimumSelection?.toLong() ?: 0L
            )
        }
        if (onboardingObj.suggestedLeagueCountries != null) {
            myEntryPoint.provideDataStore().setValue(
                SUGGESTED_COUNTRY, onboardingObj.suggestedLeagueCountries.toStringOrEmpty()
            )
        }
    }

    private suspend fun coreItemSetup() {
        Firebase.remoteConfig.apply {
            Timber.tag(TAG).d("SYNC_WITH_FIRESTORE -> ${getBoolean(SYNC_WITH_FIRESTORE)} ")
            myEntryPoint.provideDataStore()
                .setValue(API_FOOTBALL_API_KEY, getString(API_FOOTBALL_API_KEY))
            myEntryPoint.provideDataStore()
                .setValue(SYNC_WITH_FIRESTORE, getBoolean(SYNC_WITH_FIRESTORE))
            myEntryPoint.provideDataStore().setValue(BASE_URL, getString(BASE_URL))
        }
    }

    private suspend fun secondUrlSetup() {
        val secondaryUrls = Firebase.remoteConfig.getString(SECONDARY_APP_URLS)
        Timber.tag(TAG).d("SecondaryUrls -> ${secondaryUrls} ")

        val secondaryUrlsObj = myEntryPoint.provideJson().decodeFromString<List<SecondaryUrl>>(secondaryUrls)
        secondaryUrlsObj.forEach {
            Timber.tag(TAG).d("SecondaryUrls -> ${it.key.toStringOrEmpty()} ")
            myEntryPoint.provideDataStore()
                .setValue(it.key.toStringOrEmpty(), it.url.toStringOrEmpty())
        }
    }

    private suspend fun adUnitSetup() {
        try {
            val adsConfig = myEntryPoint.provideNiaNetworkDataSource().getAdsConfig()
            Timber.tag(TAG).d("AdUnits from Centralized API -> $adsConfig")

            adsConfig.placements.values.forEach { placement ->
                // Map network mediators to database mediators
                val dbMediators = placement.mediators.map { m ->
                    com.football.score.database.model.AdMediator(
                        id = m.id,
                        mediator_name = m.mediator_name,
                        unit_id = m.unit_id,
                        role = m.role,
                        priority = m.priority,
                        is_bidding = m.is_bidding
                    )
                }

                myEntryPoint.provideDataBase().adUnitDao().insertAdUnit(
                    AdUnit(
                        key = placement.key,
                        adUnit = placement.mediators.firstOrNull { it.role == "PRIMARY" }?.unit_id ?: "",
                        adType = placement.ad_type,
                        refreshRate = placement.refresh_rate,
                        mediators = dbMediators
                    )
                )
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to sync AdUnits from Centralized API")
            // Fallback to Firebase for legacy support if needed, or just log
            val adUnits = Firebase.remoteConfig.getString(AD_UNITS)
            if (adUnits.isNotEmpty() && adUnits != "[]") {
                val adUnitsObj = myEntryPoint.provideJson().decodeFromString<List<AdUnitsItem>>(adUnits)
                adUnitsObj.forEach {
                    myEntryPoint.provideDataBase().adUnitDao().insertAdUnit(
                        AdUnit(
                            adUnit = it.adUnit.toStringOrEmpty(),
                            key = it.key.toStringOrEmpty(),
                            secondaryValue = it.secondaryValue
                        )
                    )
                }
            }
        }
    }

    private suspend fun inAppUpdateSetup() {
        val inAppUpdate = Firebase.remoteConfig.getString(IN_APP_UPDATE_SETUP)
        val inAppUpdateObj = myEntryPoint.provideJson().decodeFromString<InAppUpdate>(inAppUpdate)
        Timber.tag(
            TAG
        ).d(
            "ForceUpdateVersionCode-> ${inAppUpdateObj.forceUpdateVersionCode.toStringOrEmpty()} "
        )
        Timber.tag(TAG)
            .d("EnableInAppUpdate-> ${inAppUpdateObj.enableInAppUpdate.toStringOrEmpty()} ")
        Timber.tag(TAG).d("InAppUpdateType-> ${inAppUpdateObj.updateType.toStringOrEmpty()} ")

        inAppUpdateObj.forceUpdateVersionCode?.let {
            myEntryPoint.provideDataStore().setValue(
                FORCE_APP_VERSION_CODE, it
            )
        }
        inAppUpdateObj.flexibleUpdateVersionCode?.let {
            myEntryPoint.provideDataStore().setValue(
                FLEXIBLE_APP_VERSION_CODE, it
            )
        }

        inAppUpdateObj.enableInAppUpdate?.let {
            myEntryPoint.provideDataStore().setValue(ENABLE_IN_APP_UPDATE, it)
        }

        inAppUpdateObj.updateType?.let {
            myEntryPoint.provideDataStore().setValue(IN_APP_UPDATE_TYPE, it)
        }
    }

    private suspend fun fetchAndActivateRemoteConfig() {
        val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = cacheExpiration
        }
        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.fetchAndActivate().await()
    }
}
