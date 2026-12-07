package com.aliernfrog.ensimanager.util.extension

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

fun Color.Companion.randomWithoutTransparency(): Color {
    val cl = Color(
        red = (0..255).random(),
        green = (0..255).random(),
        blue = (0..255).random(),
        alpha = 255
    )
    return cl
}

val Color.contrastingContentColor: Color
    get() = if (this.luminance() > 0.5f) Color.Black else Color.White