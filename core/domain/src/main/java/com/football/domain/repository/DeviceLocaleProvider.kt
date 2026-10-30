package com.football.domain.repository

/**
 * Interface abstracting device locale and telephony country code retrieval,
 * isolating platform Android framework dependencies from the domain layer.
 */
interface DeviceLocaleProvider {
    fun getCountryCode(): String
    fun getLocaleCountry(): String
}
