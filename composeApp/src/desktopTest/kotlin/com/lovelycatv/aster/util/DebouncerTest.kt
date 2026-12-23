package com.lovelycatv.aster.util

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DebouncerTest {
    @Test
    fun allowsFirstAcquireAndBlocksWithinInterval() {
        val debouncer = Debouncer(1000L)
        assertTrue(debouncer.tryAcquire(now = 10_000L))
        assertFalse(debouncer.tryAcquire(now = 10_999L))
    }

    @Test
    fun allowsAcquireOnceIntervalElapsed() {
        val debouncer = Debouncer(1000L)
        assertTrue(debouncer.tryAcquire(now = 10_000L))
        assertTrue(debouncer.tryAcquire(now = 11_000L))
        assertFalse(debouncer.tryAcquire(now = 11_500L))
    }

    @Test
    fun blockedAcquireDoesNotExtendInterval() {
        val debouncer = Debouncer(1000L)
        assertTrue(debouncer.tryAcquire(now = 10_000L))
        assertFalse(debouncer.tryAcquire(now = 10_600L))
        assertTrue(debouncer.tryAcquire(now = 11_000L))
    }
}
