package com.skyliner2008.jarvis

import com.skyliner2008.jarvis.ai.JarvisPersona
import com.skyliner2008.jarvis.data.providers.ApiKeyTester
import com.skyliner2008.jarvis.i18n.AppLanguage
import com.skyliner2008.jarvis.i18n.LocaleManager
import com.skyliner2008.jarvis.i18n.stringsFor
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class I18nTest {

    @AfterTest
    fun tearDown() {
        LocaleManager.resetForTesting(AppLanguage.THAI)
        JarvisPersona.isPetMode = false
    }

    @Test
    fun testFromCodeAndResolveSystemFallback() {
        assertEquals(AppLanguage.THAI, AppLanguage.fromCode("th"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("EN"))
        assertEquals(AppLanguage.CHINESE, AppLanguage.fromCode("zh"))
        assertEquals(AppLanguage.VIETNAMESE, AppLanguage.fromCode("vi"))
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromCode("id"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromCode("system"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromCode("unknown"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromCode(null))

        // SYSTEM resolution including Android legacy "in" for Indonesian and unknown fallback -> ENGLISH
        assertEquals(AppLanguage.THAI, AppLanguage.SYSTEM.resolve("th"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.SYSTEM.resolve("en-US"))
        assertEquals(AppLanguage.CHINESE, AppLanguage.SYSTEM.resolve("zh-Hans-CN"))
        assertEquals(AppLanguage.VIETNAMESE, AppLanguage.SYSTEM.resolve("vi_VN"))
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.SYSTEM.resolve("id"))
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.SYSTEM.resolve("in"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.SYSTEM.resolve("fr"))
    }

    @Test
    fun testAllFiveLanguagePacksAreCompleteAndDistinct() {
        val welcomeTitles = mutableSetOf<String>()
        val settingsTitles = mutableSetOf<String>()

        for (lang in AppLanguage.concreteLanguages) {
            val s = stringsFor(lang)
            assertEquals(lang, s.language)

            // Verify critical fields across every section are non-blank
            assertTrue(s.common.save.isNotBlank(), "${lang.code}: common.save blank")
            assertTrue(s.common.cancel.isNotBlank(), "${lang.code}: common.cancel blank")
            assertTrue(s.nav.settings.isNotBlank(), "${lang.code}: nav.settings blank")
            assertTrue(s.chat.welcomeTitle.isNotBlank(), "${lang.code}: chat.welcomeTitle blank")
            assertTrue(s.settings.languageSectionTitle.isNotBlank(), "${lang.code}: settings.languageSectionTitle blank")
            assertTrue(s.settings.permNotifTitle.isNotBlank(), "${lang.code}: settings.permNotifTitle blank")
            assertTrue(s.live.liveConnected.isNotBlank(), "${lang.code}: live.liveConnected blank")
            assertTrue(s.avatar.settingsTitle.isNotBlank(), "${lang.code}: avatar.settingsTitle blank")
            assertTrue(s.drive.movingStatus.isNotBlank(), "${lang.code}: drive.movingStatus blank")
            assertTrue(s.specialist.meetingTitle.isNotBlank(), "${lang.code}: specialist.meetingTitle blank")
            assertTrue(s.specialist.translateTitle.isNotBlank(), "${lang.code}: specialist.translateTitle blank")
            assertEquals(14, s.specialist.languageNames.size, "${lang.code}: expected 14 translate language labels")
            assertTrue(s.automation.alertsHeader.isNotBlank(), "${lang.code}: automation.alertsHeader blank")
            assertEquals(7, s.automation.weekdaysShort.size, "${lang.code}: expected 7 weekday short labels")
            assertTrue(s.trading.autoTradingEngine.isNotBlank(), "${lang.code}: trading.autoTradingEngine blank")
            assertTrue(s.backtest.emptyTitle.isNotBlank(), "${lang.code}: backtest.emptyTitle blank")
            assertTrue(s.chart.settingsTitle.isNotBlank(), "${lang.code}: chart.settingsTitle blank")
            assertTrue(s.tools.capabilitiesHeader.isNotBlank(), "${lang.code}: tools.capabilitiesHeader blank")

            // Prompts & greetings
            assertTrue(lang.alertStyleDirective().isNotBlank(), "${lang.code}: alertStyleDirective blank")
            assertTrue(lang.liveSignalAlertSystemPrompt().isNotBlank(), "${lang.code}: liveSignalAlertSystemPrompt blank")
            assertTrue(lang.meetingSummaryPrompt("sample").contains("sample"), "${lang.code}: meetingSummaryPrompt missing transcript")
            assertTrue(lang.liveGreeting(isPet = false).isNotBlank(), "${lang.code}: liveGreeting blank")
            assertTrue(lang.liveGreeting(isPet = true).isNotBlank(), "${lang.code}: pet liveGreeting blank")

            welcomeTitles.add(s.chat.welcomeTitle)
            settingsTitles.add(s.nav.settings)
        }

        // All 5 packs must have distinct localized strings
        assertEquals(5, welcomeTitles.size, "Expected 5 distinct welcome titles across TH/EN/ZH/VI/ID")
        assertEquals(5, settingsTitles.size, "Expected 5 distinct settings titles across TH/EN/ZH/VI/ID")
    }

    @Test
    fun testJarvisPersonaLanguageOverrideSync() {
        // Default Thai preserves base prompt without appending override
        LocaleManager.setLanguage(AppLanguage.THAI)
        assertFalse(JarvisPersona.CHAT_SYSTEM_PROMPT.contains("[APP LANGUAGE OVERRIDE"))
        assertFalse(JarvisPersona.LIVE_SYSTEM_PROMPT.contains("[APP LANGUAGE OVERRIDE"))

        // Switching to English injects override into Chat, External, Live, and Pet Live prompts
        LocaleManager.setLanguage(AppLanguage.ENGLISH)
        assertTrue(JarvisPersona.CHAT_SYSTEM_PROMPT.contains("[APP LANGUAGE OVERRIDE"))
        assertTrue(JarvisPersona.CHAT_SYSTEM_PROMPT.contains("English"))
        assertTrue(JarvisPersona.EXTERNAL_SYSTEM_PROMPT.contains("[APP LANGUAGE OVERRIDE"))
        assertTrue(JarvisPersona.LIVE_SYSTEM_PROMPT.contains("VOICE PRONUNCIATION"))

        JarvisPersona.isPetMode = true
        assertTrue(JarvisPersona.LIVE_SYSTEM_PROMPT.contains("robotic pet personality in English"))

        // Switching to Chinese updates immediately
        LocaleManager.setLanguage(AppLanguage.CHINESE)
        assertTrue(JarvisPersona.CHAT_SYSTEM_PROMPT.contains("Simplified Chinese"))
        assertTrue(JarvisPersona.LIVE_SYSTEM_PROMPT.contains("Simplified Chinese"))
    }

    @Test
    fun testApiKeyTesterHintsFollowActiveLanguage() {
        val hints = mutableSetOf<String>()
        for (lang in AppLanguage.concreteLanguages) {
            LocaleManager.setLanguage(lang)
            val softHint = ApiKeyTester.geminiPrefixHint("custom-key-1234567890")
            assertTrue(!softHint.isNullOrBlank(), "${lang.code}: geminiPrefixHint blank")
            hints.add(softHint!!)

            val emptyErr = ApiKeyTester.validateFormat("gemini", "")
            assertTrue(!emptyErr.isNullOrBlank(), "${lang.code}: emptyErr blank")

            val okMsg = ApiKeyTester.TestResult(ok = true, latencyMs = 120, modelsFound = 5).displayMessage
            assertTrue(okMsg.contains("5 models"), "${lang.code}: displayMessage missing count")
        }
        assertEquals(5, hints.size, "Expected 5 distinct localized non-standard prefix hints")
    }
}
