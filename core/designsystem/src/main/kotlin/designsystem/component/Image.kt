package designsystem.component

import android.content.Context
import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Size
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.football.common.R

@Composable
fun RoundedIcon(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
    size: Int = 100 // Size in dp
) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape), // Apply CircleShape to clip the image
        tint = MaterialTheme.colorScheme.onSurface
    )
}

@Composable

fun FootImage(
    url: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = "TeamIcon",
    contentScale: ContentScale = ContentScale.Fit
) {
    // A missing/broken crest URL (common for lower-league teams the API has no logo for)
    // otherwise renders Coil's bare "broken image" glyph — a neutral placeholder reads as
    // finished rather than as a loading failure.
    AsyncImage(
        model = url,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        placeholder = painterResource(R.drawable.ic_league_default),
        error = painterResource(R.drawable.ic_league_default)
    )
}

suspend fun loadBitmapFromUrl(url: String, context: Context): Bitmap? {
    val imageLoader = ImageLoader(context) // context is the ApplicationContext or Activity context

    val request = ImageRequest.Builder(context)
        .data(url)
        .build()

    val result = imageLoader.execute(request)

    return if (result is SuccessResult) {
        result.drawable.toBitmap() // Converts the drawable to a Bitmap
    } else {
        null
    }
}

@Composable

fun FootPlayerImage(
    url: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,

    ) {
    AsyncImage(
        model = url,
        contentDescription = "Player",
        modifier = modifier,
        contentScale = contentScale,
        placeholder = painterResource(R.drawable.ic_default_user),
        error = painterResource(R.drawable.ic_default_user)
    )
}

@Composable

fun FootLottieAnimation(@RawRes animation: Int, modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(animation)) // your lottie JSON file here
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = LottieConstants.IterateForever // Make the animation repeat indefinitely
    )

    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier

    )
}

@Composable

fun NiaImage(
    @DrawableRes drawableRes: Int,
    modifier: Modifier = Modifier,
    contentDescription: String?
) {
    Image(
        painter = painterResource(id = drawableRes),
        contentDescription = contentDescription,
        modifier,
    )
}

@Composable

fun SmallTeamIcon(
    url: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = "TeamIcon",
) {
    AsyncImage(
        model = url,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit,
        placeholder = painterResource(R.drawable.ic_league_default),
        error = painterResource(R.drawable.ic_league_default)
    )
}

@Composable

fun SmallRoundIcon(
    url: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = "TeamIcon",
    contentScale: ContentScale = ContentScale.Inside
) {
    AsyncImage(
        model = url,
        contentDescription = contentDescription,
        modifier = modifier.clip(CircleShape), contentScale = contentScale

    )
}

@Composable
fun SmallFlagIcon(url: String, contentDescription: String?, modifier: Modifier = Modifier) {
    val painter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .decoderFactory(SvgDecoder.Factory())
            .data(url)
            .placeholder(R.drawable.ic_league_default)
            .error(R.drawable.ic_league_default)
            .size(Size.ORIGINAL) // Set the target size to load the image at.
            .build()
    )
    Image(
        painter = painter,
        contentDescription = "Flag",
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape),
        contentScale = ContentScale.Crop
    )
}

// ==========================================
// PREVIEWS FOR IMAGE COMPONENTS
// ==========================================

@Preview(name = "FootImage (Light)", showBackground = true)
@Preview(
    name = "FootImage (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun FootImagePreview() {
    designsystem.theme.FootballTheme {
        Surface {
            FootImage(
                url = "https://media.api-sports.io/football/leagues/39.png",
                modifier = Modifier.size(60.dp),
                contentDescription = "league logo"
            )
        }
    }
}

@Preview(name = "SmallTeamIcon", showBackground = true)
@Composable
fun SmallTeamIconPreview() {
    designsystem.theme.FootballTheme {
        Surface {
            SmallTeamIcon(
                url = "https://media.api-sports.io/football/teams/33.png",
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

@Preview(name = "RoundedIcon", showBackground = true)
@Composable
fun RoundedIconPreview() {
    designsystem.theme.FootballTheme {
        Surface {
            RoundedIcon(
                imageVector = designsystem.icon.NiaIcons.Add,
                contentDescription = "Add",
                size = 40
            )
        }
    }
}