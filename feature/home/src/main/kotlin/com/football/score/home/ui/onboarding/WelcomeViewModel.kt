package com.football.score.home.ui.onboarding

import androidx.lifecycle.ViewModel
import com.football.domain.domain.SettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val settingsUseCase: SettingsUseCase
) : ViewModel() {

    suspend fun getPrivacyPolicyUrl(): Flow<String?> =
        settingsUseCase.getPrivacyPolicyUrl()
}
