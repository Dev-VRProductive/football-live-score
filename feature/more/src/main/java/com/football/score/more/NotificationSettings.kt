package com.football.score.more

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.football.common.R
import com.football.model.alerts.AlertEntity
import com.football.model.alerts.AlertPresets
import com.football.ui.alerts.AlertPresetChip
import com.football.ui.alerts.presetLabel
import designsystem.component.SmallSpace

/** The Notifications row in More. */
@Composable
internal fun NotificationsItem(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable(onClick = onClick)
    ) {
        SmallSpace()
        Icon(
            imageVector = Icons.Default.Notifications,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.align(Alignment.CenterVertically)
        )
        SmallSpace()
        Column {
            Text(text = stringResource(R.string.alert_settings_title))
            Text(text = stringResource(R.string.alert_settings_subtitle), style = moreDescStyle())
        }
    }
}

private class DefaultRow(val entity: AlertEntity, val label: Int, val hint: Int)

private val DEFAULT_ROWS = listOf(
    DefaultRow(AlertEntity.TEAM, R.string.alert_settings_teams, R.string.alert_settings_teams_hint),
    DefaultRow(AlertEntity.MATCH, R.string.alert_settings_matches, R.string.alert_settings_matches_hint),
    DefaultRow(AlertEntity.LEAGUE, R.string.alert_settings_leagues, R.string.alert_settings_leagues_hint),
)

/**
 * The preset each new follow starts with, per entity, plus a shortcut to Android's per-category
 * settings. A choice made in an item's own alert sheet always wins over these defaults.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NotificationSettingsSheet(
    defaults: Map<AlertEntity, String>,
    onDefaultSelected: (AlertEntity, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
        ) {
            Text(
                text = stringResource(R.string.alert_settings_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            SectionLabel(R.string.alert_settings_defaults)
            for (row in DEFAULT_ROWS) {
                val selected = defaults[row.entity] ?: AlertPresets.builtInDefault(row.entity)
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                    Text(text = stringResource(row.label), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = stringResource(row.hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (preset in AlertPresets.presetsFor(row.entity)) {
                        AlertPresetChip(
                            label = stringResource(presetLabel(preset.id)),
                            selected = preset.id == selected,
                            onClick = { onDefaultSelected(row.entity, preset.id) },
                        )
                    }
                }
            }
            SectionLabel(R.string.alert_settings_android)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { context.openAlertCategories() }
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.alert_settings_categories), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = stringResource(R.string.alert_settings_categories_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
            }
        }
    }
}

@Composable
private fun SectionLabel(label: Int) {
    Text(
        text = stringResource(label).uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 20.dp, top = 18.dp, bottom = 4.dp),
    )
}

/** Android's notification settings for this app, where each alert category can be tuned. */
private fun Context.openAlertCategories() {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.fromParts("package", packageName, null))
    }
    startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
