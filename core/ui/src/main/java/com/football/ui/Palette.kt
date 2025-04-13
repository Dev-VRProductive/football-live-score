package com.football.ui

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.palette.graphics.Palette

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
