package com.lovelycatv.aster.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.dao.ItemFieldDao
import com.lovelycatv.aster.db.entity.ItemFieldEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ItemFieldDaoTest {
    private fun createDatabase(): AsterDatabase = Room.inMemoryDatabaseBuilder<AsterDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

    @Test
    fun readsAndDeletesAcrossChunkBoundary() = runBlocking {
        val database = createDatabase()
        try {
            val dao = database.itemFieldDao()
            // 条目数量超过单批上限，验证分批查询与删除覆盖全部标识
            val itemIds = (1..ItemFieldDao.CHUNK_SIZE + 1).map { index -> index.toLong() }
            dao.insertAll(
                itemIds.map { itemId ->
                    ItemFieldEntity(
                        itemId = itemId,
                        fieldKey = "username",
                        valueIv = "iv",
                        valueCiphertext = "ciphertext",
                        valueMac = "mac",
                    )
                },
            )

            assertEquals(itemIds.size, dao.observeByItemIds(itemIds).first().size)
            assertEquals(itemIds.size, dao.allByItemIds(itemIds).size)

            dao.deleteByItemIds(itemIds)
            assertTrue(dao.allByItemIds(itemIds).isEmpty())
        } finally {
            database.close()
        }
    }
}
