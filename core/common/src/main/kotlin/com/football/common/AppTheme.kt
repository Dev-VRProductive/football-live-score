package com.football.common

import androidx.annotation.StringRes

enum class AppTheme(@StringRes val stringInt: Int) {
    APP_THEME(R.string.system_default),
    DARK(R.string.dark_theme),
    LIGHT(R.string.light_theme)
}