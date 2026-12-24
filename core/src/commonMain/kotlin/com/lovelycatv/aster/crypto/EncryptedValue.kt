package com.lovelycatv.aster.crypto

/** 字段密文，标题与字段值共用同一结构。 */
data class EncryptedValue(
    // 初始向量，base64 文本
    val iv: String,
    // 明文的 AES-256-CBC 密文，base64 文本
    val ciphertext: String,
    // 密文校验值，base64 文本
    val mac: String,
)
