package com.lovelycatv.aster.db.service

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.dsl.BuiltinTypeCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class EnumDefinitionServiceTest {
    @Test
    fun keepsStoredEnumWhenItIsNewerThanBuiltin() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<AsterDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        try {
            val dao = database.enumDefinitionDao()
            val service = EnumDefinitionService(dao)
            val builtins = BuiltinTypeCatalog.readAllEnums()
            val enumId = builtins.keys.single()
            service.syncBuiltinDefinitions(builtins, now = 10L)
            val builtin = assertNotNull(dao.byEnumId(enumId))

            // 备份合入的更高版本定义不因启动同步而降级
            dao.insert(builtin.copy(version = builtin.version + 1, dsl = "imported", updatedAt = 20L))
            service.syncBuiltinDefinitions(builtins, now = 30L)
            val newer = assertNotNull(dao.byEnumId(enumId))
            assertEquals(builtin.version + 1, newer.version)
            assertEquals("imported", newer.dsl)
            assertEquals(20L, newer.updatedAt)

            // 同版本的内置定义仍按内容更新
            dao.insert(builtin.copy(dsl = "stale", updatedAt = 40L))
            service.syncBuiltinDefinitions(builtins, now = 50L)
            assertEquals(builtin.dsl, assertNotNull(dao.byEnumId(enumId)).dsl)
        } finally {
            database.close()
        }
    }
}
