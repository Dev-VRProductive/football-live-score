package com.football.score.matches.ui.detail.tabItem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.football.model.FixtureDetail
import designsystem.F11Card
import designsystem.component.MinSpace
import designsystem.component.SmallSpace

@Composable
fun MatchInfoCard(
    fixtureInfo: FixtureDetail.Response.Fixture,
    modifier: Modifier = Modifier
) {
    F11Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "MATCH INFO",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Date & Time
            fixtureInfo.date?.let { date ->
                InfoRow(
                    label = "Date & Time",
                    value = formatFixtureDate(date),
                    icon = Icons.Default.DateRange
                )
                MinSpace()
            }

            // Status
            fixtureInfo.status?.long?.let { status ->
                InfoRow(
                    label = "Status",
                    value = status,
                    icon = Icons.Default.Info
                )
                MinSpace()
            }

            // Referee
            if (!fixtureInfo.referee.isNullOrBlank()) {
                InfoRow(
                    label = "Referee",
                    value = fixtureInfo.referee!!,
                    icon = Icons.Default.Person
                )
                MinSpace()
            }

            // Venue
            fixtureInfo.venue?.let { venue ->
                if (!venue.name.isNullOrBlank()) {
                    InfoRow(
                        label = "Venue",
                        value = "${venue.name}${if (!venue.city.isNullOrBlank()) ", ${venue.city}" else ""}",
                        icon = Icons.Default.Place
                    )
                }
            }
        }
    }
}

private fun formatFixtureDate(dateString: String): String {
    return try {
        val inputFormat =
            java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", java.util.Locale.getDefault())
        val outputFormat =
            java.text.SimpleDateFormat("EEEE, d MMM yyyy, h:mm a", java.util.Locale.getDefault())
        val date = inputFormat.parse(dateString)
        if (date != null) outputFormat.format(date) else dateString
    } catch (e: Exception) {
        dateString
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        SmallSpace()
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
