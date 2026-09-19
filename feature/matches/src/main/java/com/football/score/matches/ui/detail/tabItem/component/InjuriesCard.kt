package com.football.score.matches.ui.detail.tabItem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.football.common.extensions.toStringOrEmpty
import com.football.model.Injuries
import designsystem.F11Card
import designsystem.component.FootPlayerImage
import designsystem.component.SmallSpace

@Composable
fun InjuriesCard(
    injuries: Injuries,
    modifier: Modifier = Modifier
) {
    val responses = injuries.response?.filterNotNull() ?: return
    if (responses.isEmpty()) return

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
                text = "ABSENTEES",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            responses.forEachIndexed { index, response ->
                InjuryItem(response)
                if (index < responses.size - 1) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun InjuryItem(response: Injuries.Response) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FootPlayerImage(
            url = response.player?.photo.toStringOrEmpty(),
            modifier = Modifier.size(40.dp)
        )
        SmallSpace()
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = response.player?.name.toStringOrEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = response.player?.type.toStringOrEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (response.player?.type?.lowercase()?.contains("suspension") == true)
                        Color.Red else MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = " • ",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Text(
                    text = response.player?.reason.toStringOrEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
        SmallSpace()
        FootPlayerImage(
            url = response.team?.logo.toStringOrEmpty(),
            modifier = Modifier.size(20.dp)
        )
    }
}
