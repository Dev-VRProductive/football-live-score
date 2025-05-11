package designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt

@Composable
fun CustomLinearProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
    progressColor: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = modifier
            .clip(
                shape = RoundedCornerShape(10.dp),
            )
            .background(
                color = Color("#5CD9D9D9".toColorInt())
            )
            .drawBehind {
                // Draw background
                drawRect(backgroundColor)

                // Draw progress bar
                val progressWidth = size.width * progress
                drawRect(
                    color = progressColor,
                    size = size.copy(width = progressWidth)
                )
            }
    )
}