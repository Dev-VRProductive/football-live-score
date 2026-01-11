package com.football.data.repository.datastore

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.football.common.AppTheme
import com.football.common.LocaleHelper
import com.football.common.extensions.toStringOrEmpty
import com.football.datastore.keys.PreferencesKeys
import com.football.datastore.keys.PreferencesKeys.isOnboardingDone
import com.football.datastore.keys.PreferencesKeys.syncWithFirestore
import com.football.domain.repository.DataStoreRepository
import com.football.model.AppConfiguration
import com.football.model.InAppUpdateConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class DataStoreRepositoryImp @Inject constructor(private val context: androidx.datastore.core.DataStore<Preferences>) :
    DataStoreRepository {


    override suspend fun getString(key: String): Flow<String> {
        return context.data.map {
            it[stringPreferencesKey(key)].toStringOrEmpty()
        }
    }

    override suspend fun setValue(key: String, value: Any) {

        context.edit {
            if (value is Boolean) {
                it[booleanPreferencesKey(key)] = value
            } else if (value is Long) {
                it[longPreferencesKey(key)] = value
            } else {
                it[stringPreferencesKey(key)] = value.toStringOrEmpty()
            }
        }

    }

    override suspend fun onBoardingCompleted() {
        context.edit {
            it[PreferencesKeys.isOnboardingDone] = true
        }
    }

    override fun isBoardingCompleted(): Flow<Boolean> {
        return context.data.map {
            it[PreferencesKeys.isOnboardingDone] == true
        }
    }

    override fun isDataSync(): Flow<Boolean> {
        return context.data.map {
            it[PreferencesKeys.isSyncDone] == true
        }
    }

    override suspend fun onSyncCompleted() {
        context.edit {
            it[PreferencesKeys.isSyncDone] = true
        }
    }

    override suspend fun saveLanguage(ln: String) {
        context.edit {
            it[PreferencesKeys.LANGUAGE] = ln
        }
    }

    override suspend fun saveTheme(ln: String) {
        context.edit {
            it[PreferencesKeys.APP_THEME] = ln
        }
    }

    override suspend fun isDataSyncWithFireStore(): Flow<Boolean> {
        return context.data.map {
            it[syncWithFirestore] == true
        }
    }

    override suspend fun saveInstallTime() {
        context.edit {
            it[PreferencesKeys.appInstallTimeStamp] = System.currentTimeMillis()
            it[PreferencesKeys.appInstallTimeSaved] = true
        }
    }

    override suspend fun isAppInstalledSaved(): Flow<Boolean> {
        return context.data.map {
            it[PreferencesKeys.appInstallTimeSaved] == true
        }
    }


    override fun getAppLanguage(): Flow<String> {
        return context.data.map {
            it[PreferencesKeys.LANGUAGE] ?: LocaleHelper.getSupportedLanguage()
        }
    }

    override fun getTheme(): Flow<String> {
        return context.data.map {
            it[PreferencesKeys.APP_THEME] ?: AppTheme.APP_THEME.name
        }
    }

    override fun getAppConfiguration(): Flow<AppConfiguration> {
        return context.data.map {
            AppConfiguration(
                it[PreferencesKeys.LANGUAGE] ?: LocaleHelper.getSupportedLanguage(),
                it[PreferencesKeys.APP_THEME] ?: "",
                it[isOnboardingDone] == true
            )
        }
    }

    override fun getInAppUpdateConfiguration(): Flow<InAppUpdateConfig> {
        return context.data.map {
            InAppUpdateConfig(
                inAppUpdateEnable = it[PreferencesKeys.enableInAppUpdate] == true, // Boolean check
                updateType = it[PreferencesKeys.inAppUpdateType]
                    ?: "", // Fallback to empty string if null
                targetForcedVersion = it[PreferencesKeys.forceAppVersionCode]
                    ?: 0L // Fallback to 0L if null,
                , targetFlexibleVersion = it[PreferencesKeys.flexibleAppVersionCode]
                    ?: 0L
            )
        }
    }


    override fun getAppInstallTimeStamp(): Flow<Long> {
        return context.data.map {
            it[PreferencesKeys.appInstallTimeStamp] ?: 0
        }
    }

    override fun hasUserUsedFor7Days(): Flow<Boolean> {
        return getAppInstallTimeStamp().map { installTime ->
            if (installTime <= 0L) {
                false
            } else {
                val currentTime = System.currentTimeMillis()
                val daysSinceInstall = TimeUnit.MILLISECONDS.toDays(currentTime - installTime)
                daysSinceInstall >= 1
            }
        }
    }


    override suspend fun isInAppReviewShown(): Flow<Boolean> {
        return context.data.map {
            it[PreferencesKeys.inAppReviewShown] ?: false
        }
    }

    override suspend fun isNotificationEventTriggered(): Flow<Boolean> {
        return context.data.map {
            it[PreferencesKeys.notificationEventTriggered] ?: false
        }
    }

    override suspend fun notificationEventTriggered() {

        context.edit {
            it[PreferencesKeys.notificationEventTriggered] = true
        }
    }

    override suspend fun inAppReviewShown() {
        context.edit {
            it[PreferencesKeys.inAppReviewShown] = true
        }
    }

}