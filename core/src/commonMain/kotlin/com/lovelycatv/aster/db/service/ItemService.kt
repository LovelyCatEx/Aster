package com.lovelycatv.aster.db.service

import com.lovelycatv.aster.crypto.EncryptedValue
import com.lovelycatv.aster.crypto.VaultCrypto
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.entity.ItemEntity
import com.lovelycatv.aster.db.entity.ItemFieldEntity
import com.lovelycatv.aster.db.inTransaction
import com.lovelycatv.aster.dsl.InternalTypeIds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** 条目数据服务：以所在库的数据密钥加解密条目标题与字段值。 */
class ItemService(private val database: AsterDatabase, private val session: VaultSession) {
    private val itemDao = database.itemDao()
    private val itemFieldDao = database.itemFieldDao()
    private val typeDefinitionDao = database.typeDefinitionDao()

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeItemDetails(vaultId: Long): Flow<VaultItemDetails> =
        itemDao.observeByVault(vaultId).flatMapLatest { items ->
            val itemIds = items.map(ItemEntity::id)
            if (itemIds.isEmpty()) {
                flowOf(VaultItemDetails(details = emptyList(), undecryptableCount = 0))
            } else {
                itemFieldDao.observeByItemIds(itemIds).map { fields ->
                    // 每次发射重新取会话密钥，锁定后立即不再输出明文
                    val dataKey = session.dataKey(vaultId)
                        ?: return@map VaultItemDetails(details = emptyList(), undecryptableCount = 0)
                    val fieldsByItem = fields.groupBy { field -> field.itemId }
                    val details = items.mapNotNull { item ->
                        decryptDetail(item, fieldsByItem[item.id].orEmpty(), dataKey)
                    }
                    VaultItemDetails(details = details, undecryptableCount = items.size - details.size)
                }
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeItemDetail(itemId: Long): Flow<ItemDetail?> =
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

    /** 写入条目与字段密文，库未解锁时不写入并返回 false。 */
    suspend fun createItem(
        vaultId: Long,
        typeId: String,
        title: String,
        fields: Map<String, String>,
        now: Long,
        folderId: Long = 0,
    ): Boolean {
        // 1. 未解锁的库不写入条目
        val dataKey = session.dataKey(vaultId) ?: return false

        // 2. 条目主体、标题密文与字段密文在同一事务内写入，新条目排在列表顶部
        inTransaction(database) {
            val titleCipher = VaultCrypto.encryptField(dataKey, title.trim())
            val sortOrder = (itemDao.minSortOrder(vaultId) ?: 0L) - 1L
            val itemId = itemDao.insert(
                ItemEntity(
                    vaultId = vaultId,
                    typeId = typeId,
                    folderId = folderId,
                    typeVersion = typeDefinitionDao.byTypeId(typeId)?.version ?: 0,
                    titleIv = titleCipher.iv,
                    titleCiphertext = titleCipher.ciphertext,
                    titleMac = titleCipher.mac,
                    sortOrder = sortOrder,
                    createdAt = now,
                    updatedAt = now,
                ),
            )

            // 逐字段加密后写入，空值字段不落库
            val fieldEntities = fields
                .filterValues { it.isNotBlank() }
                .map { (fieldKey, value) ->
                    val encrypted = VaultCrypto.encryptField(dataKey, value)
                    ItemFieldEntity(
                        itemId = itemId,
                        fieldKey = fieldKey,
                        valueIv = encrypted.iv,
                        valueCiphertext = encrypted.ciphertext,
                        valueMac = encrypted.mac,
                    )
                }
            if (fieldEntities.isNotEmpty()) {
                itemFieldDao.insertAll(fieldEntities)
            }
        }
        return true
    }

    /** 重写条目内容与字段密文，条目缺失或库未解锁时忽略并返回 false。 */
    suspend fun updateItem(
        itemId: Long,
        title: String,
        fields: Map<String, String>,
        folderId: Long,
        now: Long,
    ): Boolean {
        // 1. 按条目所属库取数据密钥，条目缺失或库未解锁时忽略更新
        val item = itemDao.findById(itemId) ?: return false
        val dataKey = session.dataKey(item.vaultId) ?: return false

        // 2. 在单一事务内更新标题密文、类型版本与所属文件夹，并重建字段密文，空值字段不落库
        inTransaction(database) {
            val titleCipher = VaultCrypto.encryptField(dataKey, title.trim())
            itemDao.updateContent(
                itemId = itemId,
                titleIv = titleCipher.iv,
                titleCiphertext = titleCipher.ciphertext,
                titleMac = titleCipher.mac,
                typeVersion = typeDefinitionDao.byTypeId(item.typeId)?.version ?: item.typeVersion,
                folderId = folderId,
                updatedAt = now,
            )
            itemFieldDao.deleteByItemId(itemId)
            val fieldEntities = fields
                .filterValues { it.isNotBlank() }
                .map { (fieldKey, value) ->
                    val encrypted = VaultCrypto.encryptField(dataKey, value)
                    ItemFieldEntity(
                        itemId = itemId,
                        fieldKey = fieldKey,
                        valueIv = encrypted.iv,
                        valueCiphertext = encrypted.ciphertext,
                        valueMac = encrypted.mac,
                    )
                }
            if (fieldEntities.isNotEmpty()) {
                itemFieldDao.insertAll(fieldEntities)
            }
        }
        return true
    }

    suspend fun setFavorite(itemId: Long, favorite: Boolean) {
        itemDao.updateFavorite(itemId = itemId, favorite = favorite)
    }

    suspend fun reorderItems(orderedIds: List<Long>) {
        inTransaction(database) {
            orderedIds.forEachIndexed { index, itemId ->
                itemDao.updateSortOrder(itemId = itemId, sortOrder = index.toLong())
            }
        }
    }

    suspend fun deleteItem(itemId: Long) {
        // 删除文件夹时先把子项上移到其父文件夹，避免子项因指向已删除的目录而不显示
        inTransaction(database) {
            val item = itemDao.findById(itemId)
            if (item != null && item.typeId == InternalTypeIds.DIRECTORY) {
                itemDao.moveFolderChildren(fromFolderId = itemId, folderId = item.folderId)
            }
            itemFieldDao.deleteByItemId(itemId)
            itemDao.deleteById(itemId)
        }
    }

    /** 删除文件夹：内容上移到 [targetFolderId]（0 为顶层），或 [deleteContents] 为真时连同子树一并删除。 */
    suspend fun deleteFolder(
        folderId: Long,
        targetFolderId: Long,
        deleteContents: Boolean,
    ): Boolean {
        // 1. 目标必须是文件夹且所在库已解锁
        val folder = itemDao.findById(folderId) ?: return false
        if (folder.typeId != InternalTypeIds.DIRECTORY) return false
        if (session.dataKey(folder.vaultId) == null) return false

        // 2. 连同内容删除时收集整棵子树的标识，字段与条目在同一事务内删除
        if (deleteContents) {
            inTransaction(database) {
                val all = itemDao.allByVault(folder.vaultId)
                // 已收集的标识不再向下展开，文件夹层级异常成环时也能终止
                val subtreeIds = mutableListOf(folderId)
                var frontier = listOf(folderId)
                while (frontier.isNotEmpty()) {
                    val children = all
                        .filter { item -> item.folderId in frontier && item.id !in subtreeIds }
                        .map(ItemEntity::id)
                    subtreeIds += children
                    frontier = children
                }
                itemFieldDao.deleteByItemIds(subtreeIds)
                subtreeIds.forEach { id -> itemDao.deleteById(id) }
            }
            return true
        }

        // 3. 未删除内容时把直接子项上移到目标文件夹，再删除文件夹本身
        inTransaction(database) {
            itemDao.moveFolderChildren(fromFolderId = folderId, folderId = targetFolderId)
            itemFieldDao.deleteByItemId(folderId)
            itemDao.deleteById(folderId)
        }
        return true
    }

    // 标题解密失败时丢弃该条目，字段解密失败时丢弃该字段
    private fun decryptDetail(item: ItemEntity, fields: List<ItemFieldEntity>, dataKey: ByteArray): ItemDetail? {
        val title = VaultCrypto.decryptField(
            dataKey,
            EncryptedValue(iv = item.titleIv, ciphertext = item.titleCiphertext, mac = item.titleMac),
        ) ?: return null
        val decryptedFields = fields.mapNotNull { field ->
            val value = VaultCrypto.decryptField(
                dataKey,
                EncryptedValue(iv = field.valueIv, ciphertext = field.valueCiphertext, mac = field.valueMac),
            ) ?: return@mapNotNull null
            DecryptedItemField(
                id = field.id,
                itemId = field.itemId,
                groupKey = field.groupKey,
                groupIndex = field.groupIndex,
                fieldKey = field.fieldKey,
                value = value,
            )
        }
        return ItemDetail(
            item = DecryptedItem(
                id = item.id,
                vaultId = item.vaultId,
                typeId = item.typeId,
                folderId = item.folderId,
                typeVersion = item.typeVersion,
                title = title,
                favorite = item.favorite,
                sortOrder = item.sortOrder,
                createdAt = item.createdAt,
                updatedAt = item.updatedAt,
            ),
            fields = decryptedFields,
        )
    }
}
