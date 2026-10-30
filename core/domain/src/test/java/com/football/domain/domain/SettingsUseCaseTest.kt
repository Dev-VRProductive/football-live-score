package com.football.domain.domain

import com.football.common.AppTheme
import com.football.domain.fake.FakeDataStoreRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SettingsUseCaseTest {

    private lateinit var dataStoreRepository: FakeDataStoreRepository
    private lateinit var settingsUseCase: SettingsUseCase

    @Before
    fun setup() {
        dataStoreRepository = FakeDataStoreRepository()
        settingsUseCase = SettingsUseCase(dataStoreRepository)
    }

    @Test
    fun `isDarkMode returns true when theme preference is DARK regardless of system theme`() {
        assertTrue(settingsUseCase.isDarkMode(isSystemDark = false, themePreference = AppTheme.DARK.name))
        assertTrue(settingsUseCase.isDarkMode(isSystemDark = true, themePreference = AppTheme.DARK.name))
    }

    @Test
    fun `isDarkMode returns false when theme preference is LIGHT regardless of system theme`() {
        assertFalse(settingsUseCase.isDarkMode(isSystemDark = false, themePreference = AppTheme.LIGHT.name))
        assertFalse(settingsUseCase.isDarkMode(isSystemDark = true, themePreference = AppTheme.LIGHT.name))
    }

    @Test
    fun `isDarkMode delegates to isSystemDark when theme preference is system default`() {
        assertTrue(settingsUseCase.isDarkMode(isSystemDark = true, themePreference = AppTheme.APP_THEME.name))
        assertFalse(settingsUseCase.isDarkMode(isSystemDark = false, themePreference = AppTheme.APP_THEME.name))
        assertTrue(settingsUseCase.isDarkMode(isSystemDark = true, themePreference = "other"))
        assertFalse(settingsUseCase.isDarkMode(isSystemDark = false, themePreference = "other"))
    }

    @Test
    fun `parseReferralParams extracts utm parameters accurately from full URL`() {
        val url = "https://format11.com?utm_source=google&utm_medium=cpc&utm_campaign=summer_promo"
        val params = settingsUseCase.parseReferralParams(url)

        assertEquals("google", params.source)
        assertEquals("cpc", params.medium)
        assertEquals("summer_promo", params.campaign)
    }

    @Test
    fun `parseReferralParams handles query string without host`() {
        val query = "utm_source=twitter&utm_medium=social&utm_campaign=launch"
        val params = settingsUseCase.parseReferralParams(query)

        assertEquals("twitter", params.source)
        assertEquals("social", params.medium)
        assertEquals("launch", params.campaign)
    }

    @Test
    fun `parseReferralParams returns empty strings for missing parameters`() {
        val query = "utm_source=facebook"
        val params = settingsUseCase.parseReferralParams(query)

        assertEquals("facebook", params.source)
        assertEquals("", params.medium)
        assertEquals("", params.campaign)
    }

    @Test
    fun `getAppConfiguration emits configured app settings`() = runTest {
        val config = settingsUseCase.getAppConfiguration().first()
        assertEquals("en", config.language)
        assertEquals("system", config.appTheme)
        assertEquals(false, config.isOnboardingDone)
    }

    @Test
    fun `getInAppUpdateConfiguration emits update parameters`() = runTest {
        val update = settingsUseCase.getInAppUpdateConfiguration().first()
        assertEquals("FLEXIBLE", update.updateType)
        assertFalse(update.inAppUpdateEnable)
    }
}
