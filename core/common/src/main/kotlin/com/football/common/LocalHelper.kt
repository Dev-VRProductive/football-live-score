package com.football.common

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import java.util.Locale

object LocaleHelper {
    fun setLocale(context: Context, language: String): Context? {
        val locale = if (language == "pt-rBR") {
            Locale("pt", "BR")
        } else {
            Locale(language)
        }

        Locale.setDefault(locale)
        val config = Configuration()
        config.setLocale(locale)
        config.setLayoutDirection(locale)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return context.createConfigurationContext(config)
        } else {
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
            return context
        }
    }

    fun getSupportedLanguage(): String {
        val locale = Locale.getDefault()
        val language = locale.language  // e.g., "en", "pl", "pt"
        val country = locale.country    // e.g., "US", "PL", "BR"
        return when {
            language == "en" -> "en"
            language == "pl" -> "pl"
            language == "es" -> "es"
            language == "pt" && country == "BR" -> "pt-rBR"
            else -> "en"  // Default to English
        }
    }
}