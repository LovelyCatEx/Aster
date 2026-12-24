package com.lovelycatv.aster.backup

import kotlinx.serialization.Serializable

/** 备份中的单段密文，标题与字段值共用。 */
@Serializable
data class BackupCipher(
    // 初始向量，base64 文本
    val iv: String,
    // 密文，base64 文本
    val ciphertext: String,
    // 密文校验值，base64 文本
    val mac: String,
)
