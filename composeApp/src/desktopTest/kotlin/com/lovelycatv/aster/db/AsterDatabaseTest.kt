package com.lovelycatv.aster.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.service.VaultService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class AsterDatabaseTest {
    @Test
    fun ensureDefaultVaultCreatesOnce() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<AsterDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        try {
            val service = VaultService(database.vaultDao())
            val first = service.ensureDefaultVault(now = 1L)
            val second = service.ensureDefaultVault(now = 2L)
            assertEquals(VaultService.DEFAULT_VAULT_ID, first.id)
            assertEquals(first, second)
            assertEquals(listOf(first), service.listVaults())
        } finally {
            database.close()
        }
    }
}
