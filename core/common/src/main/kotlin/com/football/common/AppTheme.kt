package com.football.common

import androidx.annotation.DrawableRes

enum class AppTheme(@DrawableRes val drawableInt: Int) {
    APP_THEME(R.string.system_default),
    DARK(R.string.dark_theme),
    LIGHT(R.string.light_theme)
}