package com.football.domain.domain

import com.football.domain.repository.DeviceLocaleProvider
import javax.inject.Inject

/**
 * Pure domain UseCase managing core regional and locale business logic.
 * Decoupled from Android framework classes (Context, TelephonyManager) via [DeviceLocaleProvider].
 */
class CoreUseCase @Inject constructor(
    private val deviceLocaleProvider: DeviceLocaleProvider
) {
    fun getLocaleCountry(): String = deviceLocaleProvider.getLocaleCountry()

    fun getCountryCode(): String = deviceLocaleProvider.getCountryCode()

    fun isUserInIndia(): Boolean = getCountryCode() == "IN"

    fun resolveOnboardingCountry(bootstrapCountry: String?): String {
        if (!bootstrapCountry.isNullOrEmpty()) return bootstrapCountry
        val localeCountry = getLocaleCountry()
        return if (localeCountry.isNotEmpty()) localeCountry else "Brazil"
    }
}