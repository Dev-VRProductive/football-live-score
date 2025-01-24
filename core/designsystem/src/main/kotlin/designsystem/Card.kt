package designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun FzCard(
    modifier: Modifier, content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSystemInDarkTheme()) CardDarkColor else CardLightColor),
        content = content,
        border = BorderStroke(1.dp, Color(0x1AFFFFFF)),
    )
}

@Composable
fun FzCard(
    modifier: Modifier = Modifier, onClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSystemInDarkTheme()) CardDarkColor else CardLightColor),
        content = content,
        border = BorderStroke(1.dp, Color(0x1AFFFFFF)),
        onClick = onClick
    )
}

internal val CardLightColor = Color(0xFFFFFFFF)
internal val CardDarkColor = Color(0x5CD9D9D9)