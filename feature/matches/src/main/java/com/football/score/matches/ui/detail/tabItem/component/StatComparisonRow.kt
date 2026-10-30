package com.football.score.matches.ui.detail.tabItem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.football.ui.readableTextColor
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StatComparisonRow(
    title: String,
    homeValue: String,
    awayValue: String,
    homeProgress: Float,
    awayProgress: Float,
    homeColor: Color,
    awayColor: Color = MaterialTheme.colorScheme.secondary,
    modifier: Modifier = Modifier
) {
    val isHomeLeader = homeProgress > awayProgress
    val isAwayLeader = awayProgress > homeProgress
    val isTied = !isHomeLeader && !isAwayLeader

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatValuePill(
                value = homeValue,
                isLeader = isHomeLeader,
                isTied = isTied,
                color = homeColor
            )
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            StatValuePill(
                value = awayValue,
                isLeader = isAwayLeader,
                isTied = isTied,
                color = awayColor
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home Progress Bar (Right Aligned)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(homeProgress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                        .background(
                            if (isHomeLeader || isTied) {
                                Brush.horizontalGradient(
                                    listOf(homeColor.copy(alpha = 0.75f), homeColor)
                                )
                            } else {
                                SolidColor(homeColor.copy(alpha = 0.35f))
                            }
                        )
                )
            }

            // Center Separator
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            )

            // Away Progress Bar (Left Aligned)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(awayProgress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                        .background(
                            if (isAwayLeader || isTied) {
                                Brush.horizontalGradient(
                                    listOf(awayColor, awayColor.copy(alpha = 0.75f))
                                )
                            } else {
                                SolidColor(awayColor.copy(alpha = 0.35f))
                            }
                        )
                )
            }
        }
    }
}

@Composable
private fun StatValuePill(
    value: String,
    isLeader: Boolean,
    isTied: Boolean,
    color: Color
) {
    val shape = RoundedCornerShape(8.dp)
    val pillModifier = if (isLeader) {
        Modifier
            .clip(shape)
            .background(color)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    } else if (isTied) {
        Modifier
            .clip(shape)
            .background(color.copy(alpha = 0.18f))
            .border(BorderStroke(1.dp, color.copy(alpha = 0.45f)), shape)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    } else {
        Modifier
            .clip(shape)
            .background(color.copy(alpha = 0.10f))
            .border(BorderStroke(1.dp, color.copy(alpha = 0.22f)), shape)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    }

    Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        // The leader's pill is filled with its team colour, which may be yellow or white
        color = if (isLeader) color.readableTextColor() else MaterialTheme.colorScheme.onSurface,
        modifier = pillModifier
    )
}
