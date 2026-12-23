package com.lovelycatv.aster.db.service

import com.lovelycatv.aster.crypto.VaultCrypto
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.entity.ItemEntity
import com.lovelycatv.aster.db.entity.ItemFieldEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlin.random.Random

/** 条目数据服务：以所在库的数据密钥加解密条目标题与字段值。 */
class ItemService(private val database: AsterDatabase, private val session: VaultSession) {
    private val itemDao = database.itemDao()
    private val itemFieldDao = database.itemFieldDao()

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeItemDetails(vaultId: String): Flow<List<ItemDetail>> =
        itemDao.observeByVault(vaultId).flatMapLatest { items ->
            val itemIds = items.map(ItemEntity::id)
            if (itemIds.isEmpty()) {
                flowOf(emptyList())
            } else {
                itemFieldDao.observeByItemIds(itemIds).map { fields ->
                    // 每次发射重新取会话密钥，锁定后立即不再输出明文
                    val dataKey = session.dataKey(vaultId) ?: return@map emptyList()
                    val fieldsByItem = fields.groupBy { field -> field.itemId }
                    items.mapNotNull { item ->
                        decryptDetail(item, fieldsByItem[item.id].orEmpty(), dataKey)
                    }
                }
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeItemDetail(itemId: String): Flow<ItemDetail?> =
        itemDao.observeById(itemId).flatMapLatest { item ->
            if (item == null) {
                flowOf(null)
            } else {
                itemFieldDao.observeByItemId(itemId).map { fields ->
                    val dataKey = session.dataKey(item.vaultId) ?: return@map null
                    decryptDetail(item, fields, dataKey)
                }
            }
        }

    suspend fun createItem(
        vaultId: String,
        typeId: String,
        title: String,
        fields: Map<String, String>,
        now: Long,
    ) {
        // 1. 未解锁的库不写入条目
        val dataKey = session.dataKey(vaultId) ?: return

        // 2. 生成条目与字段的密文实体，空值字段不落库
        val itemId = newId("item", now)
        val fieldEntities = fields
            .filterValues { it.isNotBlank() }
            .map { (fieldKey, value) ->
                ItemFieldEntity(
                    id = newId("field", now),
                    itemId = itemId,
                    fieldKey = fieldKey,
                    value = VaultCrypto.encryptField(dataKey, value),
                )
            }

        // 3. 新条目插入列表顶部，排序值取当前最小值减一
        val sortOrder = (itemDao.minSortOrder(vaultId) ?: 0L) - 1L
        itemDao.insert(
            ItemEntity(
                id = itemId,
                vaultId = vaultId,
                typeId = typeId,
                title = VaultCrypto.encryptField(dataKey, title.trim()),
                sortOrder = sortOrder,
                createdAt = now,
                updatedAt = now,
            ),
        )
        if (fieldEntities.isNotEmpty()) {
            itemFieldDao.insertAll(fieldEntities)
        }
    }

    suspend fun updateItem(
        itemId: String,
        title: String,
        fields: Map<String, String>,
        now: Long,
    ) {
        // 1. 按条目所属库取数据密钥，条目缺失或库未解锁时忽略更新
        val vaultId = itemDao.findById(itemId)?.vaultId ?: return
        val dataKey = session.dataKey(vaultId) ?: return

        // 2. 更新标题密文并重建字段密文，空值字段不落库
        itemDao.updateTitle(itemId = itemId, title = VaultCrypto.encryptField(dataKey, title.trim()), updatedAt = now)
        itemFieldDao.deleteByItemId(itemId)
        val fieldEntities = fields
            .filterValues { it.isNotBlank() }
            .map { (fieldKey, value) ->
                ItemFieldEntity(
                    id = newId("field", now),
                    itemId = itemId,
                    fieldKey = fieldKey,
                    value = VaultCrypto.encryptField(dataKey, value),
                )
            }
        if (fieldEntities.isNotEmpty()) {
            itemFieldDao.insertAll(fieldEntities)
        }
    }

    suspend fun setFavorite(itemId: String, favorite: Boolean) {
        itemDao.updateFavorite(itemId = itemId, favorite = favorite)
    }

    suspend fun reorderItems(orderedIds: List<String>) {
        orderedIds.forEachIndexed { index, itemId ->
            itemDao.updateSortOrder(itemId = itemId, sortOrder = index.toLong())
        }
    }

    suspend fun deleteItem(itemId: String) {
        itemFieldDao.deleteByItemId(itemId)
        itemDao.deleteById(itemId)
    }

    // 标题解密失败时丢弃该条目，字段解密失败时丢弃该字段
    private fun decryptDetail(item: ItemEntity, fields: List<ItemFieldEntity>, dataKey: ByteArray): ItemDetail? {
        val title = VaultCrypto.decryptField(dataKey, item.title) ?: return null
        val decryptedFields = fields.mapNotNull { field ->
            val value = VaultCrypto.decryptField(dataKey, field.value) ?: return@mapNotNull null
            field.copy(value = value)
        }
        return ItemDetail(item = item.copy(title = title), fields = decryptedFields)
    }

    private fun newId(prefix: String, now: Long): String =
        "$prefix-$now-${Random.nextLong().toULong().toString(16)}"
}
