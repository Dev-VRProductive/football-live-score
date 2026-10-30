package com.football.ui.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.football.common.R

/** Opens the alert sheet from a detail-screen header; drawn like the star next to it. */
@Composable
fun AlertBellButton(
    alertsOn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(40.dp)
            .clip(CircleShape)
            .background(Color(0xFFE8E8E8))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (alertsOn) Icons.Filled.NotificationsActive else Icons.Outlined.NotificationsOff,
            contentDescription = stringResource(if (alertsOn) R.string.alert_bell_on else R.string.alert_bell_off),
            tint = Color(0xFF5F6368),
            modifier = Modifier.size(22.dp),
        )
    }
}
