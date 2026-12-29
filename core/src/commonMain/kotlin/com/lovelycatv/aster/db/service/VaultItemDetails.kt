package com.lovelycatv.aster.db.service

/** 库内条目的解密结果，标题校验失败的条目被丢弃并计入数量。 */
data class VaultItemDetails(
    // 解密成功的条目
    val details: List<ItemDetail>,
    // 标题校验失败而被丢弃的条目数
    val undecryptableCount: Int,
)
