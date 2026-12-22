package com.lovelycatv.aster.i18n

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal object AppLocale {
    const val PREFERENCE_KEY = "language"
    const val ENGLISH = "en"
    const val CHINESE_SIMPLIFIED = "zh-cn"

    val supportedTags = listOf(ENGLISH, CHINESE_SIMPLIFIED)

    var current: String by mutableStateOf(systemAppLocale())
        private set

    fun apply(tag: String) {
        if (tag !in supportedTags) return
        applyPlatformLocale(tag)
        current = tag
    }
}
