package com.lovelycatv.aster.backup

import kotlinx.serialization.Serializable

/** 备份中的主密码包装，与数据库 vault_key 记录的各列对应。 */
@Serializable
data class BackupKeyWrapper(
    // PBKDF2 迭代次数
    val iterations: Int,
    // 随机盐，base64 文本
    val salt: String,
    // 初始向量，base64 文本
    val iv: String,
    // 数据密钥密文，base64 文本
    val ciphertext: String,
    // 密文校验值，base64 文本
    val mac: String,
)
