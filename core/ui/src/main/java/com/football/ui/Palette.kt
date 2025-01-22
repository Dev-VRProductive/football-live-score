package com.football.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette

fun getDominantColor(bitmap: Bitmap,color:(Color)-> Unit){
    Log.e( "getDominantColor: ", "onMethod")

    Palette.from(bitmap).generate { palette ->
        val swatch = palette?.vibrantSwatch
        Log.e( "getDominantColor: ", "vibrantSwatch")

        if (swatch != null) {
            Log.e( "getDominantColor: ", "vibrantSwatch: NotNull")

            color.invoke(Color(swatch.rgb))
        }
    }
}