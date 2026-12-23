package com.lovelycatv.aster.ui.security

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AutoLockTimeoutTest {
    @Test
    fun mapsTimeoutOptionsToMillis() {
        assertEquals(0L, AutoLockTimeout.timeoutMillis(AutoLockTimeout.IMMEDIATE))
        assertEquals(60_000L, AutoLockTimeout.timeoutMillis(AutoLockTimeout.ONE_MINUTE))
        assertEquals(5 * 60_000L, AutoLockTimeout.timeoutMillis(AutoLockTimeout.FIVE_MINUTES))
        assertEquals(15 * 60_000L, AutoLockTimeout.timeoutMillis(AutoLockTimeout.FIFTEEN_MINUTES))
        assertNull(AutoLockTimeout.timeoutMillis(AutoLockTimeout.NEVER))
    }

    @Test
    fun ignoresUnknownTag() {
        AutoLockTimeout.apply(AutoLockTimeout.FIVE_MINUTES)
        AutoLockTimeout.apply("unknown")
        assertEquals(AutoLockTimeout.FIVE_MINUTES, AutoLockTimeout.current)
    }
}
