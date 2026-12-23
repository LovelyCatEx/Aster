package com.lovelycatv.aster.ui.security

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** 应用退到后台后的自动锁定超时选项。 */
internal object AutoLockTimeout {
    const val PREFERENCE_KEY = "auto_lock_timeout"
    const val IMMEDIATE = "immediate"
    const val ONE_MINUTE = "1m"
    const val FIVE_MINUTES = "5m"
    const val FIFTEEN_MINUTES = "15m"
    const val NEVER = "never"

    val supportedTags = listOf(IMMEDIATE, ONE_MINUTE, FIVE_MINUTES, FIFTEEN_MINUTES, NEVER)

    var current: String by mutableStateOf(FIVE_MINUTES)
        private set

    fun apply(tag: String) {
        if (tag !in supportedTags) return
        current = tag
    }

    /** 超时毫秒数，IMMEDIATE 为 0，NEVER 为 null。 */
    fun timeoutMillis(tag: String = current): Long? = when (tag) {
        IMMEDIATE -> 0L
        ONE_MINUTE -> 60_000L
        FIVE_MINUTES -> 5 * 60_000L
        FIFTEEN_MINUTES -> 15 * 60_000L
        else -> null
    }
}
