package com.lovelycatv.aster.crypto

/** 主密码派生密钥对数据密钥的包装，各段以 base64 文本独立存放。 */
data class PasswordKeyWrapper(
    // PBKDF2 迭代次数
    val iterations: Int,
    // 随机盐，base64 文本
    val salt: String,
    // 初始向量，base64 文本
    val iv: String,
    // 数据密钥的 AES-256-CBC 密文，base64 文本
    val ciphertext: String,
    // 密文校验值，base64 文本
    val mac: String,
)
