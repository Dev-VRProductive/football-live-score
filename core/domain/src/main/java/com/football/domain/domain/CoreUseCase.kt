package com.football.domain.domain

import android.content.Context
import android.telephony.TelephonyManager
import android.util.Log
import java.util.Locale
import javax.inject.Inject

class CoreUseCase @Inject constructor(
    private val context: Context
) {
    fun getLocaleCountry(): String {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        val countryCode =
            tm.networkCountryIso.uppercase(Locale.getDefault()) // Get ISO country code
        Log.e("Test: ", Locale("", countryCode).displayCountry)
        return Locale("", countryCode).displayCountry

    }


}