package com.lovelycatv.aster.util

/**
 * 操作防抖闸门，记录上一次放行时刻并忽略间隔内的重复触发。
 */
class Debouncer(private val intervalMillis: Long = DEFAULT_INTERVAL_MILLIS) {
    private var lastAcquiredAt: Long? = null

    /** 距上次放行已达 [intervalMillis] 时记录 [now] 并返回 true，否则返回 false。 */
    fun tryAcquire(now: Long = currentTimeMillis()): Boolean {
        val last = lastAcquiredAt
        if (last != null && now - last < intervalMillis) return false
        lastAcquiredAt = now
        return true
    }

    private companion object {
        const val DEFAULT_INTERVAL_MILLIS = 1000L
    }
}
