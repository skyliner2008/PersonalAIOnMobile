package com.skyliner2008.jarvis.i18n

import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages

actual fun getSystemLanguageCode(): String = runCatching {
    val first = NSLocale.preferredLanguages.firstOrNull()?.toString().orEmpty()
    first.substringBefore("-").substringBefore("_").lowercase().ifBlank { "en" }
}.getOrDefault("en")
