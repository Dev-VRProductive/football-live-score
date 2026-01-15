package com.football.domain.domain

import android.content.Context
import android.telephony.TelephonyManager
import java.util.Locale
import javax.inject.Inject

class CoreUseCase @Inject constructor(
    private val context: Context
) {
    fun getLocaleCountry(): String {
        return Locale("", getCountryCode()).displayCountry
    }

    fun getCountryCode(): String {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        var countryCode = tm.networkCountryIso
        if (countryCode.isNullOrEmpty()) {
            countryCode = tm.simCountryIso
        }
        if (countryCode.isNullOrEmpty()) {
            countryCode = Locale.getDefault().country
        }
        return countryCode.uppercase(Locale.getDefault())
    }

    fun isUserInIndia(): Boolean = getCountryCode() == "IN"
}