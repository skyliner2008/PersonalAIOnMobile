package com.skyliner2008.jarvis.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Reactive global locale store shared between Compose UI, [com.skyliner2008.jarvis.ai.JarvisPersona],
 * background alert evaluators, TTS engines, and TradingView/LWC charts.
 *
 * Initial default is [AppLanguage.THAI] so headless unit tests that do not initialize SQLite
 * retain backward-compatible Thai prompt assertions; [com.skyliner2008.jarvis.controller.SettingsController]
 * loads the persisted `"app_language"` setting (defaulting to [AppLanguage.SYSTEM] on fresh install)
 * and updates [LocaleManager] immediately on startup.
 */
object LocaleManager {
    private val _language = MutableStateFlow(AppLanguage.THAI)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    /** The concrete resolved language (never [AppLanguage.SYSTEM]). */
    val resolved: AppLanguage
        get() = _language.value.resolve()

    /** Current active [AppStrings] pack (for non-Composable callers like Android services/checklists). */
    val strings: AppStrings
        get() = stringsFor(_language.value)

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
    }

    fun setLanguageFromCode(code: String?) {
        _language.value = AppLanguage.fromCode(code)
    }

    /** Resets in-memory state (used by unit tests). */
    fun resetForTesting(lang: AppLanguage = AppLanguage.THAI) {
        _language.value = lang
    }
}

val LocalStrings = compositionLocalOf<AppStrings> { StringsTh }
val LocalAppLanguage = compositionLocalOf<AppLanguage> { AppLanguage.THAI }

@Composable
fun ProvideAppStrings(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    val strings = stringsFor(language)
    CompositionLocalProvider(
        LocalStrings provides strings,
        LocalAppLanguage provides language,
        content = content
    )
}
