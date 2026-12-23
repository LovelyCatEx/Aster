package com.lovelycatv.aster.db.service

import com.lovelycatv.aster.db.entity.ItemEntity
import com.lovelycatv.aster.db.entity.ItemFieldEntity

data class ItemDetail(
    val item: ItemEntity,
    val fields: List<ItemFieldEntity>,
)
