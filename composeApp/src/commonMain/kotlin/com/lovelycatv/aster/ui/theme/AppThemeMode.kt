package com.lovelycatv.aster.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal object AppThemeMode {
    const val PREFERENCE_KEY = "appearance"
    const val LIGHT = "light"
    const val DARK = "dark"
    const val SYSTEM = "system"

    val supportedTags = listOf(SYSTEM, LIGHT, DARK)

    var current: String by mutableStateOf(SYSTEM)
        private set

    fun apply(tag: String) {
        if (tag !in supportedTags) return
        current = tag
    }
}
