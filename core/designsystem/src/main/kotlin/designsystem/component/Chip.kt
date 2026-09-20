package designsystem.component

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import designsystem.icon.NiaIcons
import designsystem.theme.FootballTheme


/**
 * Now in Android filter chip with included leading checked icon as well as text content slot.
 *
 * @param selected Whether the chip is currently checked.
 * @param onSelectedChange Called when the user clicks the chip and toggles checked.
 * @param modifier Modifier to be applied to the chip.
 * @param enabled Controls the enabled state of the chip. When `false`, this chip will not be
 * clickable and will appear disabled to accessibility services.
 * @param label The text label content.
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun NiaFilterChip(
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: @Composable () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = { onSelectedChange(!selected) },
        label = {
            ProvideTextStyle(value = MaterialTheme.typography.labelMedium) {
                label()
            }
        },
        modifier = modifier,
        enabled = enabled,
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = NiaIcons.Check,
                    contentDescription = null,
                )
            }
        } else {
            null
        },
        shape = CircleShape,
        border = FilterChipDefaults.filterChipBorder(
            borderColor = MaterialTheme.colorScheme.onBackground,
            selectedBorderColor = MaterialTheme.colorScheme.onBackground,
            disabledBorderColor = MaterialTheme.colorScheme.onBackground.copy(
                alpha = NiaChipDefaults.DISABLED_CHIP_CONTENT_ALPHA,
            ),
            disabledSelectedBorderColor = MaterialTheme.colorScheme.onBackground.copy(
                alpha = NiaChipDefaults.DISABLED_CHIP_CONTENT_ALPHA,
            ),
            selectedBorderWidth = NiaChipDefaults.ChipBorderWidth,
            enabled = true,
            selected = true
        ),
        colors = FilterChipDefaults.filterChipColors(
            labelColor = if (selected) Color.White else MaterialTheme.colorScheme.onBackground,
            iconColor = if (selected) Color.White else MaterialTheme.colorScheme.onBackground,
            disabledContainerColor = if (selected) {
                MaterialTheme.colorScheme.onBackground.copy(
                    alpha = NiaChipDefaults.DISABLED_CHIP_CONTAINER_ALPHA,
                )
            } else {
                Color.Transparent
            },
            disabledLabelColor = MaterialTheme.colorScheme.onBackground.copy(
                alpha = NiaChipDefaults.DISABLED_CHIP_CONTENT_ALPHA,
            ),
            disabledLeadingIconColor = MaterialTheme.colorScheme.onBackground.copy(
                alpha = NiaChipDefaults.DISABLED_CHIP_CONTENT_ALPHA,
            ),
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White,
        ),
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun NiaChip(
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: @Composable () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = { onSelectedChange(!selected) },
        label = {
            ProvideTextStyle(value = MaterialTheme.typography.labelSmall) {
                label()
            }
        },
        modifier = modifier,
        enabled = enabled,
        shape = CircleShape,
        border = FilterChipDefaults.filterChipBorder(
            borderColor = MaterialTheme.colorScheme.primary, // Unselected border color
            selectedBorderColor = MaterialTheme.colorScheme.primary, // White when selected
            disabledBorderColor = MaterialTheme.colorScheme.primary,
            disabledSelectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = NiaChipDefaults.DISABLED_CHIP_CONTENT_ALPHA),
            selectedBorderWidth = NiaChipDefaults.ChipBorderWidth,
            enabled = true,
            selected = true
        ),
        colors = FilterChipDefaults.filterChipColors(
            labelColor = MaterialTheme.colorScheme.primary, // Unselected text color
            selectedLabelColor = Color.White, // White when selected
            iconColor = MaterialTheme.colorScheme.primary, // Unselected icon color
            selectedLeadingIconColor = Color.White, // White when selected
            disabledContainerColor = if (selected) {
                Color.White.copy(alpha = NiaChipDefaults.DISABLED_CHIP_CONTAINER_ALPHA)
            } else {
                Color.Transparent
            },
            disabledLabelColor = MaterialTheme.colorScheme.primary.copy(alpha = NiaChipDefaults.DISABLED_CHIP_CONTENT_ALPHA),
            disabledLeadingIconColor = MaterialTheme.colorScheme.primary.copy(alpha = NiaChipDefaults.DISABLED_CHIP_CONTENT_ALPHA),
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
        ),
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun LeagueChip(
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: @Composable () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = { onSelectedChange(!selected) },
        label = {
            ProvideTextStyle(value = MaterialTheme.typography.labelSmall) {
                label()
            }
        },
        modifier = modifier,
        enabled = enabled,
        shape = CircleShape,
        border = FilterChipDefaults.filterChipBorder(
            borderColor = Color.White, // Unselected border color
            selectedBorderColor = Color.White, // White when selected
            disabledBorderColor = Color.White,
            disabledSelectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = NiaChipDefaults.DISABLED_CHIP_CONTENT_ALPHA),
            selectedBorderWidth = NiaChipDefaults.ChipBorderWidth,
            enabled = true,
            selected = true
        ),
        colors = FilterChipDefaults.filterChipColors(
            labelColor = Color.White, // Unselected text color
            selectedLabelColor = Color.Black, // White when selected
            iconColor = MaterialTheme.colorScheme.primary, // Unselected icon color
            selectedLeadingIconColor = Color.White, // White when selected
            disabledContainerColor = if (selected) {
                Color.White.copy(alpha = NiaChipDefaults.DISABLED_CHIP_CONTAINER_ALPHA)
            } else {
                Color.Transparent
            },
            disabledLabelColor = MaterialTheme.colorScheme.primary.copy(alpha = NiaChipDefaults.DISABLED_CHIP_CONTENT_ALPHA),
            disabledLeadingIconColor = MaterialTheme.colorScheme.primary.copy(alpha = NiaChipDefaults.DISABLED_CHIP_CONTENT_ALPHA),
            selectedContainerColor = Color.White
        ),
    )
}

// Matches the reference "Live 4" pill look — a distinct chip rather than the app's usual
// green/white/red chip palette, so it reads as its own persistent status control. Follows the
// app's actually-applied theme, not the raw OS-level isSystemInDarkTheme() signal — this app has
// its own in-app theme preference (Settings > Theme) layered on top of system dark mode, so a
// device with OS dark mode on but the app set to Light (or vice versa) made isSystemInDarkTheme()
// disagree with what FootballTheme actually rendered, leaving this one chip stuck in the wrong
// palette while everything else on screen was correctly themed. Checking the resolved
// MaterialTheme.colorScheme (background is White for every light scheme this app defines, Black
// for every dark one — see Theme.kt) always matches what's actually on screen.
@Composable
private fun isAppInDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

@Composable
fun liveChipContainerColor(): Color =
    if (isAppInDarkTheme()) Color(0xFF1C1C1E) else Color(0xFFF5F5F5)

// Same solid red in both themes — a deliberate departure from this chip's usual light/dark
// pairing, since "the live filter is on" is a state change, not a theme-dependent surface.
@Composable
fun liveChipSelectedContainerColor(): Color = Color(0xFFE53935)

@Composable
fun liveChipLabelColor(): Color =
    if (isAppInDarkTheme()) Color.White else Color(0xFF2B2B2B)

@Composable
fun liveChipDotColor(): Color = Color(0xFFFF6B5B) // salmon/coral reads fine on both themes

@Composable
fun liveChipBadgeContainerColor(): Color =
    if (isAppInDarkTheme()) Color(0xFF4A241F) else Color(0xFFFBDAD7)

@Composable
fun liveChipBadgeTextColor(): Color =
    if (isAppInDarkTheme()) Color(0xFFFF8566) else Color(0xFFE3392E)

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun LiveChip(
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: @Composable () -> Unit,
    leadingIcon: @Composable () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = { onSelectedChange(!selected) },
        label = {
            ProvideTextStyle(value = MaterialTheme.typography.labelSmall) {
                label()
            }
        },
        leadingIcon = {
            leadingIcon()
        },
        modifier = modifier,
        enabled = enabled,
        shape = CircleShape,
        border = FilterChipDefaults.filterChipBorder(
            borderColor = Color.Transparent,
            selectedBorderColor = Color.Transparent,
            disabledBorderColor = Color.Transparent,
            disabledSelectedBorderColor = Color.Transparent,
            borderWidth = 0.dp,
            selectedBorderWidth = 0.dp,
            enabled = true,
            selected = selected
        ),
        // Floats over match-list content with no shadow of its own by default, so next to the
        // elevated/shadowed News FAB it reads as flat, easy-to-miss text rather than a pressable
        // control. A real elevation makes it visually "lift off" the page like the FAB does.
        elevation = FilterChipDefaults.filterChipElevation(
            elevation = 6.dp,
            pressedElevation = 2.dp,
            focusedElevation = 6.dp,
            hoveredElevation = 8.dp
        ),
        // Selecting the chip (tapping it to filter down to live matches) turns it red — a clear
        // "this is active" signal — while the unselected state keeps the existing theme-aware
        // pill color unchanged. White label/icon on selected since the theme-aware colors
        // (built for a light/dark pill, not a red one) wouldn't contrast reliably against it.
        colors = FilterChipDefaults.filterChipColors(
            labelColor = liveChipLabelColor(),
            selectedLabelColor = Color.White,
            iconColor = liveChipLabelColor(),
            selectedLeadingIconColor = Color.White,
            disabledContainerColor = liveChipContainerColor(),
            disabledLabelColor = liveChipLabelColor(),
            disabledLeadingIconColor = liveChipLabelColor().copy(alpha = NiaChipDefaults.DISABLED_CHIP_CONTENT_ALPHA),
            selectedContainerColor = liveChipSelectedContainerColor(),
            disabledSelectedContainerColor = liveChipSelectedContainerColor(),
            containerColor = liveChipContainerColor(),
        ),
    )
}


@ThemePreviews
@Composable
fun ChipPreview() {
    FootballTheme {
        NiaBackground(modifier = Modifier.size(80.dp, 20.dp)) {
            NiaFilterChip(selected = true, onSelectedChange = {}) {
                Text("Chip")
            }
        }
    }
}

@ThemePreviews
@Composable
fun SimpleChipPreview() {
    FootballTheme {
        NiaBackground(modifier = Modifier.size(80.dp, 20.dp)) {
            LeagueChip(
                modifier = Modifier.wrapContentWidth(),
                selected = true,
                onSelectedChange = {}) {
                Text("Chip", textAlign = TextAlign.Center)
            }
        }
    }
}

/**
 * Now in Android chip default values.
 */
object NiaChipDefaults {
    // TODO: File bug
    // FilterChip default values aren't exposed via FilterChipDefaults
    const val DISABLED_CHIP_CONTAINER_ALPHA = 0.12f
    const val DISABLED_CHIP_CONTENT_ALPHA = 0.38f
    val ChipBorderWidth = 1.dp
}
