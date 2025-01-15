package com.football.common

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import java.util.Locale

object LocaleHelper {
    fun setLocale(context: Context, language: String): Context? {
        val locale = Locale(language)
        Locale.setDefault(locale)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return updateResources(context, locale)
        }
        return updateResourcesLegacy(context, locale)
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun updateResources(context: Context, locale: Locale): Context? {
        val configuration = context.resources.configuration
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return context.createConfigurationContext(configuration)
    }

    private fun updateResourcesLegacy(context: Context, locale: Locale): Context {
        val resources = context.resources
        val configuration = resources.configuration
        configuration.setLocale(locale)
        resources.updateConfiguration(configuration, resources.displayMetrics)
        return context
    }
}