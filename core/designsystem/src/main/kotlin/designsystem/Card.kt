package designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import designsystem.theme.FootballTheme

@Composable
fun F11Card(
    modifier: Modifier, content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,

        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        content = content,
        border = BorderStroke(1.dp, Color(0x1AFFFFFF)),
    )
}

@Composable
fun F11Card(
    modifier: Modifier, shape: Shape, content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = shape,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        content = content,
        border = BorderStroke(1.dp, Color(0x1AFFFFFF)),
    )
}

@Composable
fun F11Card(
    modifier: Modifier = Modifier, onClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp),
        content = content,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0x1AFFFFFF)),
        onClick = onClick
    )
}

@Composable
fun F11Card(
    modifier: Modifier = Modifier,
    borderStroke: BorderStroke,
    shape: Shape,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp),
        content = content,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onPrimary),
        border = borderStroke,
        shape = shape
    )
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "F11Card (Light)", showBackground = true)
@Preview(
    name = "F11Card (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun F11CardPreview() {
    FootballTheme {
        Surface {
            F11Card(modifier = Modifier) {
                Text("Card Content")
            }
        }
    }
}
