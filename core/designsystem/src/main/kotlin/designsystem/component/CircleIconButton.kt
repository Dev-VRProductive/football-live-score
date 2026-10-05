package designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Shortcut
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

object CircleIconButtonDefaults {
    /** A light dark tint: visible on coloured headers and images without drawing the eye. */
    val ContainerColor = Color.Black.copy(alpha = 0.25f)
    val ContentColor = Color.White
}

/** Round button for header actions such as back and share. */
@Composable
fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = CircleIconButtonDefaults.ContainerColor,
    contentColor: Color = CircleIconButtonDefaults.ContentColor,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(40.dp)
            .clip(CircleShape)
            .background(containerColor)
            .debounceClick(onClick = onClick)
            .semantics { role = Role.Button },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Preview(name = "CircleIconButton", showBackground = true, backgroundColor = 0xFF1E8C3A)
@Composable
fun CircleIconButtonPreview() {
    Row(Modifier.padding(8.dp)) {
        CircleIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", onClick = {})
        CircleIconButton(Icons.AutoMirrored.Outlined.Shortcut, "Share", onClick = {})
    }
}
