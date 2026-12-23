package com.lovelycatv.aster.db.service

import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.entity.ItemEntity
import com.lovelycatv.aster.db.entity.ItemFieldEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlin.random.Random

class ItemService(private val database: AsterDatabase) {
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
                    val fieldsByItem = fields.groupBy { it.itemId }
                    items.map { item ->
                        ItemDetail(
                            item = item,
                            fields = fieldsByItem[item.id].orEmpty(),
                        )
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
                    ItemDetail(item = item, fields = fields)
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
        val itemId = newId("item", now)
        val fieldEntities = fields
            .filterValues { it.isNotBlank() }
            .map { (fieldKey, value) ->
                ItemFieldEntity(
                    id = newId("field", now),
                    itemId = itemId,
                    fieldKey = fieldKey,
                    value = value,
                )
            }
        itemDao.insert(
            ItemEntity(
                id = itemId,
                vaultId = vaultId,
                typeId = typeId,
                title = title.trim(),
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
        itemDao.updateTitle(itemId = itemId, title = title.trim(), updatedAt = now)
        itemFieldDao.deleteByItemId(itemId)
        val fieldEntities = fields
            .filterValues { it.isNotBlank() }
            .map { (fieldKey, value) ->
                ItemFieldEntity(
                    id = newId("field", now),
                    itemId = itemId,
                    fieldKey = fieldKey,
                    value = value,
                )
            }
        if (fieldEntities.isNotEmpty()) {
            itemFieldDao.insertAll(fieldEntities)
        }
    }

    suspend fun setFavorite(itemId: String, favorite: Boolean) {
        itemDao.updateFavorite(itemId = itemId, favorite = favorite)
    }

    suspend fun deleteItem(itemId: String) {
        itemFieldDao.deleteByItemId(itemId)
        itemDao.deleteById(itemId)
    }

    private fun newId(prefix: String, now: Long): String =
        "$prefix-$now-${Random.nextLong().toULong().toString(16)}"
}
