package designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import coil.size.Size
import com.football.common.extensions.toStringOrEmpty
import com.google.android.material.R
import designsystem.icon.NiaIcons

@Composable
fun BackButton(modifier: Modifier = Modifier,onAction:()->Unit) {
    Image(
        painter = painterResource(id = R.drawable.ic_arrow_back_black_24),
        modifier = Modifier
            .padding(10.dp)
            .clickable {
                onAction.invoke()
            },

        contentDescription = "Back",
    )
}
@Composable
fun RoundedIcon(
    imageVector: ImageVector,
    contentDescription: String?=null,
    modifier: Modifier = Modifier,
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
fun NiaImage(imageVector: ImageVector,
             contentDescription: String?,
             modifier: Modifier=Modifier){
    Image(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier,
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
    )
}

@Composable
fun NiaImage(@DrawableRes drawableRes: Int,
             contentDescription: String?,
             modifier: Modifier=Modifier){
    Image(
        painter = painterResource(id = drawableRes),
        contentDescription = contentDescription,
        modifier,
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
    )
}

@Composable
fun SmallTeamIcon(modifier: Modifier=Modifier,url:String,contentDescription: String?="TeamIcon",){
    AsyncImage(
        model = url,
        contentDescription = contentDescription,
        modifier = modifier, contentScale = ContentScale.Fit

    )
}

@Composable
fun SmallFlagIcon(modifier: Modifier=Modifier,url:String,contentDescription: String?,){
    val painter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .decoderFactory(SvgDecoder.Factory())
            .data(url)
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