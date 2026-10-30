package com.football.ui.alerts

import android.content.Context
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.football.common.R
import com.football.model.alerts.AlertEntity
import com.football.model.alerts.AlertKind
import com.football.model.alerts.AlertSelection
import designsystem.component.rememberEnableNotifications
import designsystem.component.rememberNotificationsEnabled
import kotlinx.coroutines.launch

/**
 * Whether an item's alert sheet is open, and how it was opened: right after a follow, closing it
 * confirms the follow; from the bell, it confirms only a change of alerts.
 */
@Stable
class AlertSheetState internal constructor(isOpen: Boolean, afterFollow: Boolean, kindsAtOpen: Set<AlertKind>?) {
    var isOpen by mutableStateOf(isOpen)
        private set
    internal var afterFollow = afterFollow
        private set

    // The alerts on when the sheet opened, so closing it can tell whether anything changed
    internal var kindsAtOpen = kindsAtOpen

    fun open() = show(afterFollow = false)

    fun openAfterFollow() = show(afterFollow = true)

    private fun show(afterFollow: Boolean) {
        this.afterFollow = afterFollow
        kindsAtOpen = null
        isOpen = true
    }

    internal fun close() {
        isOpen = false
    }

    internal companion object {
        val Saver = listSaver<AlertSheetState, Any?>(
            save = { listOf(it.isOpen, it.afterFollow, it.kindsAtOpen?.joinToString(",") { kind -> kind.name }) },
            restore = { saved ->
                val kinds = (saved[2] as String?)?.split(',')?.filter { it.isNotEmpty() }?.mapTo(mutableSetOf()) { AlertKind.valueOf(it) }
                AlertSheetState(saved[0] as Boolean, saved[1] as Boolean, kinds)
            },
        )
    }
}

@Composable
fun rememberAlertSheetState(): AlertSheetState =
    rememberSaveable(saver = AlertSheetState.Saver) { AlertSheetState(isOpen = false, afterFollow = false, kindsAtOpen = null) }

/**
 * The alert sheet for one match, team, league or player. When it closes, a snackbar on
 * [snackbarHostState] confirms what the user now gets, or offers to turn notifications on when
 * they are blocked.
 */
@Composable
fun AlertSheetHost(
    state: AlertSheetState,
    selection: AlertSelection?,
    name: String,
    snackbarHostState: SnackbarHostState,
    onPresetSelected: (String) -> Unit,
    onKindToggled: (AlertKind) -> Unit,
    imageUrl: String? = null,
    subtitle: String? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val enableNotifications = rememberEnableNotifications()
    val notificationsEnabled by rememberUpdatedState(rememberNotificationsEnabled())
    val latestSelection by rememberUpdatedState(selection)
    val latestName by rememberUpdatedState(name)

    if (!state.isOpen || selection == null) return
    LaunchedEffect(Unit) {
        if (state.kindsAtOpen == null) state.kindsAtOpen = selection.kinds
    }
    AlertSheet(
        selection = selection,
        name = name,
        imageUrl = imageUrl,
        subtitle = subtitle,
        onPresetSelected = onPresetSelected,
        onKindToggled = onKindToggled,
        onDismiss = {
            val afterFollow = state.afterFollow
            val kindsAtOpen = state.kindsAtOpen
            state.close()
            scope.launch {
                // Read here rather than at the tap, to pick up a last change saved in the meantime
                val now = latestSelection ?: return@launch
                val confirmation = alertConfirmation(afterFollow, kindsAtOpen, now, notificationsEnabled) ?: return@launch
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = context.confirmationMessage(confirmation, latestName, now),
                    actionLabel = if (confirmation.blocked) context.getString(R.string.alert_notifications_turn_on) else null,
                    // Longer when there is a button, so there is time to reach it
                    duration = if (confirmation.blocked) SnackbarDuration.Long else SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) enableNotifications()
            }
        },
    )
}

internal enum class AlertConfirmation(val blocked: Boolean) {
    FOLLOWED(blocked = false),
    CHANGED(blocked = false),
    FOLLOWED_BLOCKED(blocked = true),
    CHANGED_BLOCKED(blocked = true),
}

/** What to say once an alert sheet closes, or null when there is nothing new to confirm. */
internal fun alertConfirmation(
    afterFollow: Boolean,
    kindsAtOpen: Set<AlertKind>?,
    selection: AlertSelection,
    notificationsEnabled: Boolean,
): AlertConfirmation? {
    // A match counts as followed only while it has alerts on
    val followed = afterFollow && (selection.entity != AlertEntity.MATCH || selection.kinds.isNotEmpty())
    if (!followed && selection.kinds == kindsAtOpen) return null
    val blocked = !notificationsEnabled && selection.kinds.isNotEmpty()
    return when {
        followed && blocked -> AlertConfirmation.FOLLOWED_BLOCKED
        followed -> AlertConfirmation.FOLLOWED
        blocked -> AlertConfirmation.CHANGED_BLOCKED
        else -> AlertConfirmation.CHANGED
    }
}

private fun Context.confirmationMessage(confirmation: AlertConfirmation, name: String, selection: AlertSelection): String {
    val summary = when {
        selection.kinds.isEmpty() -> getString(R.string.alert_preset_off)
        else -> selection.presetId?.let { getString(presetLabel(it)) }
            ?: getString(R.string.alert_summary_custom, selection.kinds.size)
    }
    return when (confirmation) {
        AlertConfirmation.FOLLOWED -> getString(R.string.alert_confirm_followed, name, summary)
        AlertConfirmation.CHANGED -> getString(R.string.alert_confirm_changed, name, summary)
        AlertConfirmation.FOLLOWED_BLOCKED -> getString(R.string.alert_confirm_followed_blocked, name)
        AlertConfirmation.CHANGED_BLOCKED -> getString(R.string.alert_confirm_changed_blocked, name)
    }
}
