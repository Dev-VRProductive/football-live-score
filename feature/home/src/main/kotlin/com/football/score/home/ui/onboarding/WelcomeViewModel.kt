package com.football.score.home.ui.onboarding

import androidx.lifecycle.ViewModel
import com.football.domain.repository.DataStoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * WelcomeScreen's own, minimal ViewModel — split out from reusing :feature:more's
 * SettingViewModel, which pulled in that whole module just for this one read (and fired a
 * "settings" screen-view analytics event on init, which was wrong for the welcome screen
 * anyway).
 */
@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val dataStoreRepository: DataStoreRepository
) : ViewModel() {

    suspend fun getPrivacyPolicyUrl(): Flow<String> =
        dataStoreRepository.getString(PRIVACY_POLICY_URL_KEY)

    private companion object {
        // Mirrors core:datastore's PreferencesKeys.PRIVACY_POLICY_URL value — not imported
        // directly so this screen doesn't need a dependency on :core:datastore for one key.
        const val PRIVACY_POLICY_URL_KEY = "PRIVACY_POLICY_URL"
    }
}
