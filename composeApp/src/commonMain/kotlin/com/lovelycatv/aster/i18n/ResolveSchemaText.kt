package com.lovelycatv.aster.i18n

internal fun resolveSchemaText(text: String, locale: String): String {
    if (!text.startsWith("{{") || !text.endsWith("}}")) return text
    val key = text.substring(2, text.length - 2)
    if (key.isEmpty()) return text
    return I18nCatalogs.lookup(key, locale) ?: key
}
