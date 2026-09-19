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
            selectedLabelColor = MaterialTheme.colorScheme.onBackground,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onBackground,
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
            borderColor = MaterialTheme.colorScheme.primary, // Unselected border color
            selectedBorderColor = Color.Transparent, // White when selected
            disabledBorderColor = MaterialTheme.colorScheme.primary,
            disabledSelectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = NiaChipDefaults.DISABLED_CHIP_CONTENT_ALPHA),
            selectedBorderWidth = NiaChipDefaults.ChipBorderWidth,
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
        colors = FilterChipDefaults.filterChipColors(
            labelColor = MaterialTheme.colorScheme.primary, // Unselected text color
            selectedLabelColor = Color.White, // White when selected
            iconColor = MaterialTheme.colorScheme.primary, // Unselected icon color
            selectedLeadingIconColor = Color(0xFFFF3322), // White when selected
            disabledContainerColor = Color.White,
            disabledLabelColor = Color.White,
            disabledLeadingIconColor = MaterialTheme.colorScheme.primary.copy(alpha = NiaChipDefaults.DISABLED_CHIP_CONTENT_ALPHA),
            selectedContainerColor = Color(0xFFFF3322),
            disabledSelectedContainerColor = Color.White,
            containerColor = Color.White, // 🔥 This sets unselected chip background to white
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
