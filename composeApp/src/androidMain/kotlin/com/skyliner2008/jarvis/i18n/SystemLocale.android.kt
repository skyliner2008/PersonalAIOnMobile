package com.skyliner2008.jarvis.i18n

import java.util.Locale

actual fun getSystemLanguageCode(): String =
    runCatching { Locale.getDefault().language.lowercase() }.getOrDefault("en")
