package designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.football.common.R
import designsystem.theme.FootballTheme
import designsystem.theme.isAppInDarkTheme

/**
 * Compact icon-only toggle allowing the user to seamlessly switch between
 * viewing their favorite matches (Fav star) and all world matches (World green globe).
 *
 * Designed to be small, prominent, and unobtrusive with high elevation, smooth animations,
 * and distinct color identities (Amber for Fav, translucent Green for World).
 */
@Composable
fun MatchFilterToggle(
    onlyFavorites: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isAppInDarkTheme()
    val containerBg = if (isDark) {
        Color(0xFF1C1C1E)
    } else {
        Color(0xFFF5F5F5)
    }

    val greenIconColor = if (isDark) Color(0xFF4CAF50) else Color(0xFF2E7D32)
    val greenBgColor = if (isDark) Color(0x334CAF50) else Color(0x222E7D32)
    val amberIconColor = Color(0xFFFFA000)
    val amberBgColor = if (isDark) Color(0x33FFA000) else Color(0x22FFA000)

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerBg,
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Segment 1: Fav (Star)
            MatchFilterIconSegment(
                isSelected = onlyFavorites,
                contentDescription = stringResource(id = R.string.favorite_matches),
                icon = if (onlyFavorites) Icons.Filled.Star else Icons.Outlined.StarBorder,
                selectedIconTint = amberIconColor,
                selectedBgColor = amberBgColor,
                onClick = { if (!onlyFavorites) onToggle(true) }
            )

            Spacer(modifier = Modifier.width(3.dp))

            // Segment 2: World (Public/Globe in transparent green)
            MatchFilterIconSegment(
                isSelected = !onlyFavorites,
                contentDescription = stringResource(id = R.string.all_matches),
                icon = Icons.Filled.Public,
                selectedIconTint = greenIconColor,
                selectedBgColor = greenBgColor,
                onClick = { if (onlyFavorites) onToggle(false) }
            )
        }
    }
}

@Composable
private fun MatchFilterIconSegment(
    isSelected: Boolean,
    contentDescription: String,
    icon: ImageVector,
    selectedIconTint: Color,
    selectedBgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetBgColor = if (isSelected) selectedBgColor else Color.Transparent
    val animatedBgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = tween(durationMillis = 200),
        label = "segmentBg"
    )

    val targetIconTint = if (isSelected) {
        selectedIconTint
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    }
    val animatedIconTint by animateColorAsState(
        targetValue = targetIconTint,
        animationSpec = tween(durationMillis = 200),
        label = "segmentIconTint"
    )

    Surface(
        onClick = onClick,
        modifier = modifier.size(32.dp),
        color = animatedBgColor,
        shape = CircleShape
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(18.dp),
                tint = animatedIconTint
            )
        }
    }
}

@ThemePreviews
@Composable
fun MatchFilterToggleFavoritesPreview() {
    FootballTheme {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.padding(16.dp)) {
            MatchFilterToggle(
                onlyFavorites = true,
                onToggle = {}
            )
        }
    }
}

@ThemePreviews
@Composable
fun MatchFilterToggleAllPreview() {
    FootballTheme {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.padding(16.dp)) {
            MatchFilterToggle(
                onlyFavorites = false,
                onToggle = {}
            )
        }
    }
}

