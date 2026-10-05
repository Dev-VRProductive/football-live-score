package com.football.ui

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The most vivid colour in a team's logo, for accents tied to that team; [fallback] until known. */
@Composable
fun rememberLogoColor(url: String?, fallback: Color): Color {
    val context = LocalContext.current
    var color by remember(url) { mutableStateOf<Color?>(null) }
    LaunchedEffect(url) {
        if (url.isNullOrBlank()) return@LaunchedEffect
        val request = ImageRequest.Builder(context).data(url).allowHardware(false).build()
        val result = context.imageLoader.execute(request) as? SuccessResult ?: return@LaunchedEffect
        // Logos come from the network; one that can't be rasterised just keeps the fallback.
        color = withContext(Dispatchers.Default) {
            runCatching {
                val palette = Palette.from(result.drawable.toBitmap()).generate()
                (palette.vibrantSwatch ?: palette.darkVibrantSwatch ?: palette.dominantSwatch)
                    ?.rgb?.let { Color(it) }
            }.getOrNull()
        }
    }
    return color ?: fallback
}

fun getDominantColor(
    bitmap: Bitmap,
    defaultColor: Int = Color.Gray.toArgb(),
    color: (Long) -> Unit
) {
    val safeBitmap = getSafeBitmap(bitmap) // Ensure the bitmap is mutable
    val palette = Palette.from(safeBitmap).generate()
    color.invoke(palette.getMutedColor(defaultColor).toLong())
}

fun getLeagueColor(
    bitmap: Bitmap,
    defaultColor: Int = Color.Gray.toArgb(),
    color: (Long) -> Unit
) {
    val safeBitmap = getSafeBitmap(bitmap) // Ensure the bitmap is mutable
    val palette = Palette.from(safeBitmap).generate()
    color.invoke(palette.getDarkMutedColor(defaultColor).toLong())
}

fun getSafeBitmap(bitmap: Bitmap): Bitmap {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && bitmap.config == Bitmap.Config.HARDWARE) {
        bitmap.copy(Bitmap.Config.ARGB_8888, true)
    } else {
        bitmap
    }
}
