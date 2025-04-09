package designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Composable
fun F11Card(
    modifier: Modifier, content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,

        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onPrimary),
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onPrimary),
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onPrimary),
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

internal val CardLightColor = Color(0xFFFFFFFF)
internal val CardDarkColor = Color(0x5CD9D9D9)