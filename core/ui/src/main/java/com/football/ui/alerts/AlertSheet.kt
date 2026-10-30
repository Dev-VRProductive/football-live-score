package com.football.ui.alerts

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.football.common.R
import com.football.model.alerts.AlertEntity
import com.football.model.alerts.AlertKind
import com.football.model.alerts.AlertPresets
import com.football.model.alerts.AlertSelection
import designsystem.component.FootImage
import designsystem.component.rememberEnableNotifications
import designsystem.component.rememberNotificationsEnabled

/**
 * Which alerts to get for one match, team, league or player: a row of presets, then a switch per
 * kind grouped the way a match unfolds. Picking a preset sets the switches; any other mix shows
 * as Custom. Stateless: the screen's ViewModel owns [selection] and handles the callbacks.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertSheet(
    selection: AlertSelection,
    name: String,
    onPresetSelected: (String) -> Unit,
    onKindToggled: (AlertKind) -> Unit,
    onDismiss: () -> Unit,
    imageUrl: String? = null,
    subtitle: String? = null,
) {
    val notificationsEnabled = rememberNotificationsEnabled()
    val enableNotifications = rememberEnableNotifications()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (imageUrl != null) {
                    FootImage(url = imageUrl, contentDescription = null, modifier = Modifier.size(36.dp).clip(CircleShape))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.alert_sheet_title, name),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitle != null) {
                        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (!notificationsEnabled) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.alert_notifications_off),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = enableNotifications) { Text(stringResource(R.string.alert_notifications_turn_on)) }
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (preset in AlertPresets.presetsFor(selection.entity)) {
                    AlertPresetChip(
                        label = stringResource(presetLabel(preset.id)),
                        selected = selection.presetId == preset.id,
                        onClick = { onPresetSelected(preset.id) },
                    )
                }
                if (selection.presetId == null) {
                    AlertPresetChip(label = stringResource(R.string.alert_preset_custom), selected = true, onClick = {})
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 12.dp),
            ) {
                for (kind in AlertPresets.kindsFor(selection.entity)) {
                    KindRow(kind = kind, checked = kind in selection.kinds, onToggle = { onKindToggled(kind) })
                }
            }

            HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val count = selection.kinds.size
                    Text(
                        text = if (count == 0) stringResource(R.string.alert_count_none)
                        else pluralStringResource(R.plurals.alert_count, count, count),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = note(selection.entity, name),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Button(onClick = onDismiss) { Text(stringResource(R.string.alert_done)) }
            }
        }
    }
}

/**
 * A preset choice. Colours are set here because the theme gives containers and their content the
 * same colour, which leaves a default selected chip's label unreadable.
 */
@Composable
fun AlertPresetChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = Color.White,
        ),
    )
}

@Composable
private fun KindRow(kind: AlertKind, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch, onClick = onToggle)
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(kindLabel(kind)), style = MaterialTheme.typography.bodyLarge)
            kindHint(kind)?.let {
                Text(text = stringResource(it), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun note(entity: AlertEntity, name: String): String = when (entity) {
    AlertEntity.MATCH -> stringResource(R.string.alert_note_match)
    AlertEntity.TEAM -> stringResource(R.string.alert_note_team, name)
    AlertEntity.LEAGUE -> stringResource(R.string.alert_note_league)
    AlertEntity.PLAYER -> stringResource(R.string.alert_note_player)
}

@StringRes
fun presetLabel(presetId: String): Int = when (presetId) {
    AlertPresets.OFF -> R.string.alert_preset_off
    AlertPresets.GOALS_ONLY -> R.string.alert_preset_goals_only
    AlertPresets.ALL -> R.string.alert_preset_all
    AlertPresets.RESULTS_ONLY -> R.string.alert_preset_results_only
    AlertPresets.GOALS_AND_RESULTS -> R.string.alert_preset_goals_and_results
    else -> R.string.alert_preset_custom
}

@StringRes
private fun kindLabel(kind: AlertKind): Int = when (kind) {
    AlertKind.KICKOFF -> R.string.alert_kind_kickoff
    AlertKind.FULL_TIME -> R.string.alert_kind_full_time
    AlertKind.GOAL -> R.string.alert_kind_goal
    AlertKind.GOAL_DISALLOWED -> R.string.alert_kind_goal_disallowed
    AlertKind.RED_CARD -> R.string.alert_kind_red_card
}

@StringRes
private fun kindHint(kind: AlertKind): Int? = when (kind) {
    AlertKind.FULL_TIME -> R.string.alert_kind_full_time_hint
    AlertKind.RED_CARD -> R.string.alert_kind_red_card_hint
    else -> null
}
