package com.lovelycatv.aster.db.service

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertTrue

class VaultSessionTest {
    @Test
    fun replacesKeyAndClearsThePreviousOne() {
        val session = VaultSession()
        val previous = byteArrayOf(1, 2, 3)
        session.unlock(VAULT_ID, previous)

        val current = byteArrayOf(4, 5, 6)
        session.unlock(VAULT_ID, current)

        assertTrue(previous.all { byte -> byte == 0.toByte() })
        assertContentEquals(current, session.dataKey(VAULT_ID))
    }

    @Test
    fun keepsKeyWhenTheSameInstanceIsStoredAgain() {
        val session = VaultSession()
        val key = byteArrayOf(1, 2, 3)
        session.unlock(VAULT_ID, key)

        session.unlock(VAULT_ID, key)

        assertContentEquals(byteArrayOf(1, 2, 3), session.dataKey(VAULT_ID))
    }

    private companion object {
        const val VAULT_ID = 1L
    }
}
