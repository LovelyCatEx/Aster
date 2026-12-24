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
    // 主键，自增
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // 所属保险库标识
    @ColumnInfo(name = "vault_id")
    val vaultId: Long,
    // 该包装所用的密钥来源
    @ColumnInfo(name = "wrapper_type")
    val wrapperType: VaultKeyWrapperType,
    // PBKDF2 迭代次数，仅主密码包装有值
    @ColumnInfo(name = "iterations")
    val iterations: Int? = null,
    // 随机盐，仅主密码包装有值
    @ColumnInfo(name = "salt")
    val salt: String? = null,
    // 初始向量，base64 文本
    @ColumnInfo(name = "iv")
    val iv: String,
    // 数据密钥密文，base64 文本
    @ColumnInfo(name = "ciphertext")
    val ciphertext: String,
    // 密文校验值，自带完整性校验的平台包装为空
    @ColumnInfo(name = "mac")
    val mac: String? = null,
    // 创建时间，毫秒时间戳
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    // 最后更新时间，毫秒时间戳
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)
