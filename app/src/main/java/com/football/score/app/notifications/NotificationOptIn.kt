package com.football.score.app.notifications

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.common.extensions.recordException
import com.football.domain.domain.FavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import designsystem.component.rememberNotificationsEnabled
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * Asks for notifications once the user follows something, with Android's own permission prompt
 * only (no dialog of ours first), and only once. Below Android 13 there is no prompt to show, so
 * nothing happens.
 */
@Composable
fun NotificationOptInHost(viewModel: NotificationOptInViewModel = hiltViewModel()) {
    val notificationsEnabled = rememberNotificationsEnabled()
    val promptSubject by viewModel.promptSubject.collectAsStateWithLifecycle()
    val requestPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> viewModel.onPromptAnswered(accepted = granted) }

    LaunchedEffect(notificationsEnabled) {
        if (notificationsEnabled) viewModel.onNotificationsEnabled()
    }

    LaunchedEffect(promptSubject, notificationsEnabled) {
        if (!notificationsEnabled && promptSubject != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

sealed interface NotificationOptInUiIntent {
    data object PromptAnswered : NotificationOptInUiIntent
    data object NotificationsEnabled : NotificationOptInUiIntent
}

@HiltViewModel
class NotificationOptInViewModel @Inject constructor(
    private val favoriteUseCase: FavoriteUseCase,
    private val analyticsHelper: AnalyticsHelper,
    private val analyticsManager: com.football.analytics.AnalyticsManager = com.football.analytics.AnalyticsManager(analyticsHelper),
) : ViewModel() {

    private val errorHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "NotificationOptInViewModel coroutine error")
        throwable.recordException()
    }

    /** Name of something the user follows, while the prompt hasn't been answered yet. */
    val promptSubject: StateFlow<String?> = favoriteUseCase.getNotificationPromptSubject()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onPromptAnswered(accepted: Boolean = false) {
        viewModelScope.launch(errorHandler) {
            favoriteUseCase.markNotificationPromptShown()
            if (!accepted) {
                analyticsManager.trackNotificationSettingsChanged(alertType = "push", isEnabled = false)
            }
        }
    }

    fun onNotificationsEnabled() {
        viewModelScope.launch(errorHandler) {
            if (favoriteUseCase.isNotificationEventTriggered().first()) return@launch
            analyticsHelper.logEvent(
                AnalyticsEvent(AnalyticsEvent.Types.ENABLE_NOTIFICATIONS, listOf())
            )
            analyticsManager.trackNotificationSettingsChanged(alertType = "push", isEnabled = true)
            favoriteUseCase.markNotificationEventTriggered()
        }
    }

    fun onIntent(intent: NotificationOptInUiIntent) {
        when (intent) {
            is NotificationOptInUiIntent.PromptAnswered -> onPromptAnswered()
            is NotificationOptInUiIntent.NotificationsEnabled -> onNotificationsEnabled()
        }
    }
}
