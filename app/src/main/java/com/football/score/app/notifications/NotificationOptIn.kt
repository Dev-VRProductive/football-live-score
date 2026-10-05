package com.football.score.app.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.datastore.keys.PreferencesKeys
import com.football.domain.repository.DataStoreRepository
import com.football.domain.repository.FavoriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import designsystem.component.NotificationAlertsDialog
import designsystem.component.rememberEnableNotifications
import designsystem.component.rememberNotificationsEnabled
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Asks for notifications once the user follows something, naming what they follow,
 * instead of prompting on launch before the app has shown any value.
 */
@Composable
fun NotificationOptInHost(viewModel: NotificationOptInViewModel = hiltViewModel()) {
    val notificationsEnabled = rememberNotificationsEnabled()
    val promptSubject by viewModel.promptSubject.collectAsStateWithLifecycle()
    val enableNotifications = rememberEnableNotifications()

    LaunchedEffect(notificationsEnabled) {
        if (notificationsEnabled) viewModel.onNotificationsEnabled()
    }

    val subject = promptSubject
    if (!notificationsEnabled && subject != null) {
        NotificationAlertsDialog(
            subject = subject,
            onTurnOn = {
                viewModel.onPromptAnswered()
                enableNotifications()
            },
            onDismiss = viewModel::onPromptAnswered,
        )
    }
}

@HiltViewModel
class NotificationOptInViewModel @Inject constructor(
    favoriteRepository: FavoriteRepository,
    private val dataStoreRepository: DataStoreRepository,
    private val analyticsHelper: AnalyticsHelper,
) : ViewModel() {

    /** Name of something the user follows, while the prompt hasn't been answered yet. */
    val promptSubject: StateFlow<String?> = combine(
        flow { emitAll(favoriteRepository.getAllTeams()) },
        flow { emitAll(favoriteRepository.getAllLeagues()) },
        flow { emitAll(favoriteRepository.getAllPlayers()) },
        flow { emitAll(dataStoreRepository.getString(PreferencesKeys.NOTIFICATION_PROMPT_SHOWN)) },
    ) { teams, leagues, players, promptShown ->
        if (promptShown.toBoolean()) {
            null
        } else {
            teams.firstNotNullOfOrNull { it.name?.takeIf(String::isNotBlank) }
                ?: leagues.firstNotNullOfOrNull { it.name?.takeIf(String::isNotBlank) }
                ?: players.firstNotNullOfOrNull { it.name?.takeIf(String::isNotBlank) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onPromptAnswered() {
        viewModelScope.launch {
            dataStoreRepository.setValue(PreferencesKeys.NOTIFICATION_PROMPT_SHOWN, true.toString())
        }
    }

    fun onNotificationsEnabled() {
        viewModelScope.launch {
            if (dataStoreRepository.isNotificationEventTriggered().first()) return@launch
            analyticsHelper.logEvent(
                AnalyticsEvent(AnalyticsEvent.Types.ENABLE_NOTIFICATIONS, listOf())
            )
            dataStoreRepository.notificationEventTriggered()
        }
    }
}
