package com.lovelycatv.aster.i18n

import androidx.compose.runtime.mutableStateMapOf
import com.lovelycatv.aster.resources.Res
import kotlinx.serialization.json.Json

internal object I18nCatalogs {
    const val DEFAULT_LOCALE = "en"

    private val supportedLocales = listOf(DEFAULT_LOCALE, "zh-cn")

    // 以 Compose 状态承载，预加载完成后读取方自动重组
    private val catalogs = mutableStateMapOf<String, Map<String, String>>()

    suspend fun preload() {
        supportedLocales.forEach { locale ->
            if (locale !in catalogs) {
                catalogs[locale] = read(locale)
            }
        }
    }

    fun lookup(key: String, locale: String): String? =
        catalogs[locale.lowercase()]?.get(key) ?: catalogs[DEFAULT_LOCALE]?.get(key)

    private suspend fun read(locale: String): Map<String, String> {
        val source = Res.readBytes("files/i18n/$locale.json").decodeToString()
        return Json.decodeFromString(source)
    }
}
