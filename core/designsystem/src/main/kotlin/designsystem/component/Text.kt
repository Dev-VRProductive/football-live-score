package designsystem.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SplitHyperLinkText(
    modifier: Modifier = Modifier,
    text: String,
    link: String,
    centerAlign: Boolean = false,
    onClick:()->Unit?
) {

    val annotatedString = buildAnnotatedString {
        withStyle(
            style = SpanStyle(
                textDecoration = TextDecoration.Underline,
            )
        ) {
            append(text)
            addStringAnnotation("URL", link, start = 0, end = text.length)
        }
    }

    ClickableText(
        style = TextStyle(
            textAlign = if (centerAlign) TextAlign.Center else TextAlign.Left, color = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier,
        text = annotatedString,
        onClick = {
            onClick.invoke()
        }
    )
}


@Preview
@Composable
fun Header(modifier: Modifier=Modifier, title: String="Activity") {
    Text(
        text = title,
        modifier.padding(20.dp),
        style = TextStyle(fontWeight = FontWeight.Bold),
        fontSize = 22.sp
    )

}
@Preview
@Composable
fun Account(modifier: Modifier=Modifier, title: String="Activity") {
    Text(
        text = title,
        modifier.padding(20.dp),
        style = TextStyle(fontWeight = FontWeight.Bold),
        fontSize = 22.sp
    )

}