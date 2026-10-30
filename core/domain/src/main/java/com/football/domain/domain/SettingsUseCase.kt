package com.football.domain.domain

import com.football.datastore.keys.PreferencesKeys
import com.football.domain.repository.DataStoreRepository
import com.football.model.AppConfiguration
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SettingsUseCase @Inject constructor(
    private val dataStoreRepository: DataStoreRepository
) {
    suspend fun saveLanguage(language: String) {
        dataStoreRepository.saveLanguage(language)
    }

    suspend fun saveTheme(theme: String) {
        dataStoreRepository.saveTheme(theme)
    }

    fun getAppConfiguration(): Flow<AppConfiguration> =
        dataStoreRepository.getAppConfiguration()

    fun getInAppUpdateConfiguration(): Flow<com.football.model.InAppUpdateConfig> =
        dataStoreRepository.getInAppUpdateConfiguration()

    suspend fun isInAppReviewShown(): Flow<Boolean> =
        dataStoreRepository.isInAppReviewShown()

    suspend fun inAppReviewShown() {
        dataStoreRepository.inAppReviewShown()
    }

    fun hasUserUsedFor7Days(): Flow<Boolean> =
        dataStoreRepository.hasUserUsedFor7Days()

    suspend fun isAppInstalledSaved(): Flow<Boolean> =
        dataStoreRepository.isAppInstalledSaved()

    suspend fun saveInstallTime() {
        dataStoreRepository.saveInstallTime()
    }

    fun isDarkMode(isSystemDark: Boolean, themePreference: String): Boolean {
        return when (themePreference) {
            com.football.common.AppTheme.DARK.name -> true
            com.football.common.AppTheme.LIGHT.name -> false
            else -> isSystemDark
        }
    }

    data class ReferralParams(
        val source: String,
        val medium: String,
        val campaign: String
    )

    fun parseReferralParams(referrerUrl: String): ReferralParams {
        val query = if (referrerUrl.contains("?")) {
            referrerUrl.substringAfter("?")
        } else {
            referrerUrl
        }
        val params = query.split("&").mapNotNull {
            val parts = it.split("=", limit = 2)
            if (parts.size == 2) parts[0] to parts[1] else null
        }.toMap()

        return ReferralParams(
            source = params["utm_source"].orEmpty(),
            medium = params["utm_medium"].orEmpty(),
            campaign = params["utm_campaign"].orEmpty()
        )
    }

    suspend fun getPrivacyPolicyUrl(): Flow<String?> =
        dataStoreRepository.getString(PreferencesKeys.PRIVACY_POLICY_URL)

    suspend fun getTermsOfUseUrl(): Flow<String?> =
        dataStoreRepository.getString(PreferencesKeys.TERMS_USE_URL)
}
