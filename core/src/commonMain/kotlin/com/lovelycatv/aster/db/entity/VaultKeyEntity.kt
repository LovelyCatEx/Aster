package com.lovelycatv.aster.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 保险库数据密钥的包装记录。
 *
 * 每个保险库各有一条主密码包装，平台密钥库可用时另有系统密钥包装。
 */
@Entity(
    tableName = "vault_key",
    indices = [
        Index(value = ["vault_id"]),
    ],
)
data class VaultKeyEntity(
    // 主键，包装记录的唯一标识
    @PrimaryKey val id: String,

    // 所属保险库标识
    @ColumnInfo(name = "vault_id") val vaultId: String,

    // 该包装所用的密钥来源
    @ColumnInfo(name = "wrapper_type") val wrapperType: VaultKeyWrapperType,

    // 包装后的数据密钥密文
    val payload: String,

    // 创建时间，毫秒时间戳
    @ColumnInfo(name = "created_at") val createdAt: Long,

    // 最后更新时间，毫秒时间戳
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)
