package com.lovelycatv.aster.db.service

/** 解密后的条目元数据与标题。 */
data class DecryptedItem(
    // 条目标识
    val id: Long,
    // 所属保险库标识
    val vaultId: Long,
    // 条目所属类型标识
    val typeId: String,
    // 所属文件夹标识，0 表示位于顶层
    val folderId: Long,
    // 保存时所用类型定义的版本号
    val typeVersion: Int,
    // 标题明文
    val title: String,
    // 是否已收藏
    val favorite: Boolean,
    // 列表排序值
    val sortOrder: Long,
    // 创建时间，毫秒时间戳
    val createdAt: Long,
    // 更新时间，毫秒时间戳
    val updatedAt: Long,
)
