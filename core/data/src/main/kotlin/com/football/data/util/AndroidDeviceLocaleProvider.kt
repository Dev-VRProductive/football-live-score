package com.football.data.util

import android.content.Context
import android.telephony.TelephonyManager
import com.football.domain.repository.DeviceLocaleProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidDeviceLocaleProvider @Inject constructor(
    @ApplicationContext private val context: Context
) : DeviceLocaleProvider {

    override fun getLocaleCountry(): String {
        return Locale("", getCountryCode()).displayCountry
    }

    override fun getCountryCode(): String {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        var countryCode = tm?.networkCountryIso
        if (countryCode.isNullOrEmpty()) {
            countryCode = tm?.simCountryIso
        }
        if (countryCode.isNullOrEmpty()) {
            countryCode = Locale.getDefault().country
        }
        return countryCode.uppercase(Locale.getDefault())
    }
}
