package com.lovelycatv.aster.i18n

import java.util.Locale

internal actual fun applyPlatformLocale(localeTag: String) {
    Locale.setDefault(Locale.forLanguageTag(localeTag))
}
