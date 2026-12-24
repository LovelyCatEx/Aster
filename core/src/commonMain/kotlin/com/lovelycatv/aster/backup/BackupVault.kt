package com.lovelycatv.aster.backup

import kotlinx.serialization.Serializable

/** 备份中的单个保险库，条目密文依赖 [keyWrapper] 还原的数据密钥。 */
@Serializable
data class BackupVault(
    // 保险库名称，导入时与其他库重名则追加序号
    val name: String,
    // 创建时间，毫秒时间戳
    val createdAt: Long,
    // 最近更新时间，毫秒时间戳
    val updatedAt: Long,
    // 主密码包装的数据密钥，与库内 vault_key 记录内容一致
    val keyWrapper: BackupKeyWrapper,
    // 库内条目
    val items: List<BackupItem> = emptyList(),
)
