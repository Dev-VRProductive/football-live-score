package com.football.common.extensions

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import timber.log.Timber

fun Modifier.debugRecomposition(tag: String = "Recomposition") = this.then(
    Modifier.drawWithContent {
        Timber.d("Recomposed!")
        drawContent()
    }
)