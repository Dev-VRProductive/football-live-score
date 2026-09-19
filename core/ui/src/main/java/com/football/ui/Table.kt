package com.football.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.football.common.extensions.standingFormColor
import designsystem.theme.FootballTheme

@Composable
fun TableItem(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        modifier = modifier.padding(5.dp),
        style = TextStyle(textAlign = TextAlign.Center)
    )

}

@Composable
fun HeaderItem(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        modifier = modifier.padding(5.dp),
        style = TextStyle(fontWeight = FontWeight.Bold),
        textAlign = TextAlign.Center
    )

}

@Composable
fun StatHeaderItem(title: String, modifier: Modifier = Modifier) {
    HeaderItem(title = title, modifier = Modifier.width(42.dp))

}

@Composable
fun StatTableItem(title: String, modifier: Modifier = Modifier) {
    TableItem(title = title, modifier = Modifier.width(42.dp))

}

@Composable
fun CompactHeaderItem(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        modifier = modifier.padding(vertical = 4.dp),
        style = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        textAlign = TextAlign.End
    )
}

@Composable
fun CompactTableItem(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        modifier = modifier.padding(vertical = 4.dp),
        style = TextStyle(textAlign = TextAlign.End, fontSize = 12.sp),
        color = MaterialTheme.colorScheme.onSurface
    )
}


@Composable
fun SegmentedControl(
    modifier: Modifier = Modifier,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
) {
    Card(
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(contentColor = Color(0x66D9D9D9)),
        shape = RoundedCornerShape(15.dp)
    ) {
        Row(
            modifier = modifier
                .background(
                    Color(0x66D9D9D9)
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                Button(
                    modifier = Modifier.height(30.dp),
                    onClick = { onOptionSelected(option) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else Color.Transparent,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(15.dp),
                    contentPadding = PaddingValues(vertical = 4.dp, horizontal = 16.dp),
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun Form(it: Char, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(it.standingFormColor()), contentAlignment = Alignment.Center
    ) {
        Text(
            text = it.toString(),
            textAlign = TextAlign.Center,
            style = TextStyle(fontWeight = FontWeight.Bold, color = Color.White, fontSize = 11.sp)
        )
    }
}

@Composable
fun FillSegmentedControl(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(contentColor = Color(0x66D9D9D9)),
        shape = RoundedCornerShape(15.dp)
    ) {
        Row(
            modifier = modifier
                .background(
                    Color(0x66D9D9D9)
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                Button(
                    modifier = Modifier
                        .height(30.dp)
                        .weight(1f),
                    onClick = { onOptionSelected(option) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else Color.Transparent,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(15.dp),
                    contentPadding = PaddingValues(vertical = 4.dp, horizontal = 16.dp),
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}


// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "TableItem (Light)", showBackground = true)
@Preview(
    name = "TableItem (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun TableItemPreview() {
    FootballTheme {
        Surface { TableItem(title = "Manchester United") }
    }
}

@Preview(name = "SegmentedControl (Light)", showBackground = true)
@Preview(
    name = "SegmentedControl (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun SegmentedControlPreview() {
    FootballTheme {
        Surface {
            SegmentedControl(
                options = listOf("Home", "Away"),
                selectedOption = "Home",
                onOptionSelected = {}
            )
        }
    }
}

@Preview(name = "Form W (Light)", showBackground = true)
@Composable
fun FormPreview() {
    FootballTheme {
        Surface {
            Form(it = 'W', modifier = Modifier.size(24.dp))
        }
    }
}
