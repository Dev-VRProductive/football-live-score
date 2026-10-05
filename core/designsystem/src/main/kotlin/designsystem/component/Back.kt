package designsystem.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.football.common.R
import designsystem.theme.FootballTheme

/** The app-wide back button: a round arrow button at the start of every detail screen's header. */
@Composable
fun BackItem(
    onBack: () -> Unit,
    containerColor: Color = CircleIconButtonDefaults.ContainerColor,
    contentColor: Color = CircleIconButtonDefaults.ContentColor,
) {
    CircleIconButton(
        icon = Icons.AutoMirrored.Rounded.ArrowBack,
        contentDescription = stringResource(R.string.back),
        onClick = onBack,
        modifier = Modifier.padding(start = 4.dp),
        containerColor = containerColor,
        contentColor = contentColor
    )
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "BackItem (Light)", showBackground = true)
@Preview(
    name = "BackItem (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun BackItemPreview() {
    FootballTheme {
        Surface {
            BackItem(onBack = {})
        }
    }
}
