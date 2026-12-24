package com.lovelycatv.aster.db.service

/** 单个条目的解密视图，由 [ItemService] 组装。 */
data class ItemDetail(
    // 条目主体与解密后的标题
    val item: DecryptedItem,
    // 字段与解密后的取值
    val fields: List<DecryptedItemField>,
)
